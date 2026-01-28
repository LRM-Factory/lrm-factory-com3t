package com.senolys.com3t.migration.process;

import java.io.IOException;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Logger;

import org.apache.commons.lang3.StringUtils;
import org.jetbrains.annotations.Nullable;

import com.google.common.collect.Iterables;
import com.senolys.com3t.functional.ConditionManagement;
import com.senolys.com3t.input.CatalogReader;
import com.senolys.com3t.input.analysis.function.Function;
import com.senolys.com3t.input.analysis.model.RecordBuffer;
import com.senolys.com3t.input.format.MetaGroup;
import com.senolys.com3t.input.format.Metadata;
import com.senolys.com3t.migration.Migration;
import com.senolys.com3t.migration.model.Mapping;
import com.senolys.com3t.migration.model.ModelCase;
import com.senolys.com3t.migration.model.ModelConfiguration;
import com.senolys.com3t.migration.model.Project;
import com.senolys.com3t.migration.model.condition.Condition;
import com.senolys.com3t.migration.model.out.MigrationAttribute;
import com.senolys.com3t.migration.model.out.MigrationEntity;
import com.senolys.com3t.migration.model.out.MigrationRelationship;
import com.senolys.com3t.migration.model.out.ModelObject;
import com.senolys.com3t.migration.model.out.OntologyVocabulary;
import com.senolys.com3t.migration.service.Database;
import com.senolys.com3t.model.dto.BatchStatistics;
import com.senolys.com3t.model.dto.Outcoming;

import lombok.Getter;

public class MigrationProcess {

	private static final Logger logger = Logger.getLogger(MigrationProcess.class.getName());

	@Getter
	private Project project;

	@Getter
	private Database database;

	@Getter
	private Map<String, String> equivalences = new ConcurrentHashMap<>();

	private final ModelConfiguration configuration;

	@Getter
	private final Map<String, Integer> entityFrequency = new HashMap<>();

	@Getter
	private final Map<String, Integer> mappingFrequency = new HashMap<>();

	private final Map<String, List<MigrationEntity>> orderedEntities = new HashMap<>();

	private final Map<String, String> tableOfCorrespondances = new HashMap<>();

	private final Set<String> invalidEntities = new HashSet<>();

	private final Map<String, MigrationEntity> result = new HashMap<>();

	private final List<Integer> casesCount = new ArrayList<>();

	private final BatchStatistics.Builder statsBuilder;

	// private final EntityRepository repository;

	public MigrationProcess(Project project, final Database database, Outcoming PrimaryResponsability) {
		super();
		this.database = database;
		this.project = project;
		// this.repository = repository;
		statsBuilder = new BatchStatistics.Builder();
		statsBuilder.setRecords_count(
				project.getCatalog().getBuffers().stream().mapToInt(it -> it.getRecords().size()).sum());
		this.configuration = new ModelConfiguration(database, project, PrimaryResponsability);
		this.configuration.initialization();
	}

	public Migration exec(Project p) throws IOException {

		List<List<List<MetaGroup>>> readOfCatalog = new ArrayList<>();

		CatalogReader reader = new CatalogReader();

		for (RecordBuffer buffer : p.getCatalog().getBuffers()) {
			readOfCatalog.add(reader.getBufferData(buffer, p.getMetadataRepository(), p.getUtils()));
		}

		final List<List<MetaGroup>> data = new ArrayList<>();
		for (final List<List<MetaGroup>> list : readOfCatalog) {
			data.addAll(list);
		}

		final List<Collection<MigrationEntity>> migrated = data.stream().map(this::process).toList();

		for (final Collection<MigrationEntity> record : migrated) {
			for (final MigrationEntity migrationEntity : record) {
				if (!orderedEntities.containsKey(migrationEntity.getType())) {
					orderedEntities.put(migrationEntity.getType(), new ArrayList<>());
				}
				orderedEntities.get(migrationEntity.getType()).add(migrationEntity);
			}
		}

		Integer count = orderedEntities.keySet().stream()
				.map(n -> orderedEntities.get(n).size())
				.reduce(0, Integer::sum);
		statsBuilder.setCreated_entities_before_deduplication(count);
		logger.info("Count of Ordered Entities to deduplicate " + count);

		// final EntityValidation validator = null;

		int countDeduplicated = 0;
		// Fast Deduplication
		for (final String nClass : configuration.getOutcoming().getEntitiesClasses()) {
			countDeduplicated += fastDeduplication(orderedEntities.get(nClass), nClass, null);
		}
		statsBuilder.setFast_deduplicated_entities(countDeduplicated);

		final List<MigrationEntity> extracted = new ArrayList<>(result.values());
		statsBuilder.setCreated_entities(extracted.size());

		// deduplication was removed in a separate process
		// logger.info("Starting Normalization...");
		// automatedNormalization(extracted);
		//
		// for (Map.Entry<String, String> entry : equivalences.entrySet()) {
		// System.out.println(entry.getKey() + " : " + entry.getValue());
		// }
		// migration.setEquivalences(equivalences);

		Migration migration = new Migration();
		migration.setProject(p);
		migration.setData(extracted);

		statsBuilder.setUsed_cases(configuration.getCases().keySet());
		statsBuilder.setCasesCount(casesCount.stream().mapToInt(value -> value).sum());

		migration.setStats(statsBuilder.build());

		return migration;

	}

	/**
	 * Two-steps process which deduplicates the entities with equal DomainIdentifier
	 *
	 * @param temp      list of entities to deduplicate
	 * @param nClass    the type of entity in the list
	 * @param validator ?
	 */
	public int fastDeduplication(final List<MigrationEntity> temp, final String nClass,
								 final EntityValidation validator) {
		// ## [2-Steps] Eliminate the duplicate entities (using matching
		// attribute such as identifier)
		int count = 0;
		if (temp != null) {
			final Map<String, MigrationEntity> selectedME = new HashMap<>();

			// First step: Select the master entities
			for (final MigrationEntity migrationEntity : temp) {

				// TODO proceed of entity validation
				if (validator == null || validator.isValid(nClass, migrationEntity)) {

					// The entity can be deduplicated
					if (migrationEntity.getDomainIdentifier() != null) {

						String di = StringUtils.lowerCase(migrationEntity.getDomainIdentifier());
						di = StringUtils.normalizeSpace(di);
						di = removeSuffix(di);
						if (di.length() > 1000) {
							di = di.substring(0, 1000);
						}
						final String newID = clean(migrationEntity.getType() + di);

						statsBuilder.updateExamplesWithNewId(migrationEntity.getIdentifier(), newID);

						if (selectedME.containsKey(newID)) {
							// Compute the size score of the entity
							final MigrationEntity oldME = selectedME.get(newID);
							final int oldScore = oldME.getAttributes().size() + oldME.getRelationships().size();
							final int newScore = migrationEntity.getAttributes().size()
									+ migrationEntity.getRelationships().size();

							if (newScore > oldScore) {
								selectedME.put(newID, migrationEntity);

								// the old gives its complex relationships to the new
								copyRelationships(oldME, migrationEntity);

							} else {
								// the new gives its complex relationships to the old
								copyRelationships(migrationEntity, oldME);
							}
							count++;
						} else {

							// System.out.println("## Cleaned domain identifier: "+newID);
							selectedME.put(newID, migrationEntity);
						}
						tableOfCorrespondances.put(migrationEntity.getIdentifier(), newID);
					} else {
						// has no domainIdentifier -> cannot be fast deduplicated
						java.util.Optional<MigrationAttribute> opt = migrationEntity.getAttributes().stream()
								.filter(x -> Objects.equals(x.getType(), OntologyVocabulary.titleOfTheWork.name()))
								.findFirst();
						if (opt.isPresent()) {
							String newID = createIdentifier(migrationEntity.getType(), opt.get().getData());
							statsBuilder.updateExamplesWithNewId(migrationEntity.getIdentifier(), newID);
							migrationEntity.setIdentifier(newID);
							result.put(newID, migrationEntity);
						} else {
							result.put(migrationEntity.getIdentifier(), migrationEntity);
						}
					}
				} else {
					invalidEntities.add(migrationEntity.getIdentifier());
				}
			}

			for (final Entry<String, MigrationEntity> entry : selectedME.entrySet()) {
				final String key = entry.getKey();
				final MigrationEntity obj = entry.getValue();
				tableOfCorrespondances.put(obj.getIdentifier(), key);
				obj.setIdentifier(key);
				result.put(key, obj);
			}

			// Second step, apply the table of correspondences (i.e., change
			// relationship target to the entity which already exists)
			for (final Entry<String, MigrationEntity> entry : result.entrySet()) {
				final MigrationEntity me = entry.getValue();
				final List<MigrationRelationship> badRelationships = new ArrayList<>();
				for (final MigrationRelationship migrationRelationship : me.getRelationships()) {

					if (invalidEntities.contains(migrationRelationship.getDestIdentifier())) {
						badRelationships.add(migrationRelationship);
					} else {

						// If the target must be changed
						if (tableOfCorrespondances.containsKey(migrationRelationship.getDestIdentifier())) {

							// The new target
							final String theTarget = tableOfCorrespondances
									.get(migrationRelationship.getDestIdentifier());
							if (result.containsKey(theTarget)) {
								migrationRelationship.setDestIdentifier(theTarget);
							}
						}
					}
				}

				me.getRelationships().removeAll(badRelationships);
				badRelationships.clear();
			}
		}
		return count;
	}

	public void copyRelationships(final MigrationEntity oldME, final MigrationEntity newME) {

		// final List<String> properties = new ArrayList<>();
		// properties.add("expressionOfWork");
		// properties.add("manifestationOfExpression");

		for (final MigrationRelationship rel : oldME.getRelationships()) {
			newME.getRelationships().add(rel);
		}
	}

	// public void addSessionInfo(final HttpSession session, final String key, final
	// String value) {
	// if (session != null) {
	// session.setAttribute(key, value);
	// }
	// }

	/**
	 * Method to browse the graph of all cases (starting from root) to evaluate the
	 * record
	 *
	 * @param r list of metagroups
	 * @return migrated entities
	 */
	private Collection<MigrationEntity> process(final List<MetaGroup> r) {

		final MigrationRecord record = new MigrationRecord(r);
		final Set<ModelCase> temp = new HashSet<>();
		int casesCount = 0;

		final ModelCase root = configuration.getCases().get("root");
		final Set<ModelCase> level = new HashSet<>(root.getChilds());
		if (!level.isEmpty()) {
			do {
				for (final ModelCase modelCase : level) {
					// perform the analysis
					if (evaluateCase(modelCase, record)) {
						// the child case is validated prepare its next children
						casesCount++;
						temp.addAll(modelCase.getChilds());

						Optional<ModelObject> opt = Iterables
								.tryFind(record.getObjects(), it -> it.getType().equals("WORK")).toJavaUtil();
						opt.ifPresent(object -> statsBuilder.tryAddExample(modelCase.getIdentifier(), object));
					}
				}
				level.clear();
				level.addAll(temp);
				temp.clear();
			} while (!level.isEmpty());
		}
		record.normalize();
		record.getData().clear();

		this.casesCount.add(casesCount);

		return record.getResult().values();
	}

	public Boolean evaluateCase(final ModelCase currentCase, final MigrationRecord record) {

		boolean validated = true;

		// First organize the conditions under the reference groups
		final Map<String, List<Condition>> groups = groupConditionsByGroups(currentCase.getConditions());

		// System.out.println("\nCase: "+currentCase+" | Conditions:
		// "+currentCase.getConditions());
		// System.out.println("\nCase: "+currentCase+" | Groups: "+groups);

		// For each group of the Case
		for (final List<Condition> conditions : groups.values()) {

			boolean groupValid = false;

			// Complex state, multiple conditions
			if (conditions.size() > 1) {

				// In groups with multiple conditions, the latter should be
				// clustered under the same function usage
				final Map<String, List<Condition>> specialConditions = groupConditionsByFunctions(conditions);

				for (final List<Condition> list2 : specialConditions.values()) {

					// Get the data for all views of all conditions
					final Map<Object, LinkedList<String>> data = getConditionsRelatedData(record.getData(), list2);

					// In case of grouped conditions under the same function. We
					// can check only one condition with all the data
					// The function is responsible for dealing with such data
					final Boolean conditionResult = ConditionManagement.evaluateCondition(list2.get(0), data);

					// System.out.println("Case: "+currentCase+" | Evaluate special condition:
					// "+lc.get(0)+" | With data: "+data+" | Result:
					// "+conditionResult);

					if (conditionResult) {
						groupValid = true;
						break;
					}

				}
				// Basic state, one condition
			} else {

				final Condition c = conditions.get(0);

				// get the data related to the metadata of the current condition
				final Map<Object, LinkedList<String>> data = getConditionsRelatedData(record.getData(),
						Collections.singletonList(c));
				final Boolean conditionResult = ConditionManagement.evaluateCondition(c, data);

				// System.out.println("Case: "+currentCase+" | Evaluate condition: "+c+" | With
				// data: "+data+" | Result: "+conditionResult);

				// if only one condition is not valid, the case is
				// considered as not valid
				if (conditionResult) {
					groupValid = true;
					// break;
				}
			}

			if (!groupValid) {
				validated = false;
				break;
			}

		}

		if (validated) {

			/*
			 * if (!caseFrequency.containsKey(currentCase.getIdentifier())) {
			 * caseFrequency.put(currentCase.getIdentifier(), 0); }
			 * caseFrequency.put(currentCase.getIdentifier(),
			 * caseFrequency.get(currentCase.getIdentifier()) + 1);
			 */

			// create the objects
			// System.out.println("Case valid ! " + currentCase.getIdentifier());
			executeMappings(currentCase, record);

		} // else {
		// // System.out.println("Case not valid " + currentCase.getIdentifier());
		// }

		return validated;
	}

	/**
	 * Create a structure where conditions are grouped under reference groups (a
	 * group is an attribut of a condition)
	 *
	 * @param conditions conditions
	 * @return ?
	 */
	public Map<String, List<Condition>> groupConditionsByGroups(final List<Condition> conditions) {

		final Map<String, List<Condition>> result = new HashMap<>();
		for (final Condition condition : conditions) {
			if (!result.containsKey(condition.getGroup())) {
				result.put(condition.getGroup(), new ArrayList<>());
			}
			result.get(condition.getGroup()).add(condition);
		}

		return result;
	}

	/**
	 * Create a structure where conditions are grouped under their test function
	 *
	 * @param conditions conditions
	 * @return ?
	 */
	public Map<String, List<Condition>> groupConditionsByFunctions(final List<Condition> conditions) {

		final Map<String, List<Condition>> result = new HashMap<>();
		for (final Condition condition : conditions) {
			if (!result.containsKey(condition.getTest().getIdentifier())) {
				result.put(condition.getTest().getIdentifier(), new ArrayList<>());
			}
			result.get(condition.getTest().getIdentifier()).add(condition);
		}

		return result;
	}

	/**
	 * Get the useful data from condition View requirements and current record's
	 * data. The method construct a structure of data that fits the condition
	 * evaluation. Inside this method, the data is also transformed according to the
	 * functions related to the Views of the Conditions
	 *
	 * @param data       Data from the record
	 * @param conditions conditions
	 * @return transformed data to be used by a single or a group of conditions
	 */
	public Map<Object, LinkedList<String>> getConditionsRelatedData(final List<MetaGroup> data,
																	final List<Condition> conditions) {

		final Map<Object, LinkedList<String>> result = new HashMap<>();

		// For each data (here MetaGroup) from the record
		for (final MetaGroup mg : data) {

			// For each single field of the record
			for (final Entry<Metadata, LinkedList<String>> entry : mg.getData().entrySet()) {
				final Metadata key = entry.getKey();

				// List the conditions to get the relevant Views (for the
				// current field's metadata)
				for (final Condition condition : conditions) {

					// Ok the view is applicable
					if (key.getValue().equals(condition.getView().getMetadata().getValue())) {

						if (!result.containsKey(key.getValue())) {
							result.put(key.getValue(), new LinkedList<>());
						}

						// Compute new values (i.e., processed by functions)
						final LinkedList<String> values = entry.getValue();
						final Map<Object, LinkedList<String>> structuredValues = new HashMap<>();
						structuredValues.put(key.getValue(), new LinkedList<>());
						structuredValues.get(key.getValue()).addAll(values);
						// structuredValues is only used to fit the input of the
						// generic function evaluation method
						final List<String> temp = new LinkedList<>();
						for (final Function function : condition.getView().getFunctions()) {
							final List<Object> tempResult = function.evaluateData(structuredValues);
							for (final Object obj : tempResult) {
								temp.add((String) obj);
								//
							}
							structuredValues.get(key.getValue()).clear();
							structuredValues.get(key.getValue()).addAll(temp);
							temp.clear();
						}
						result.get(key.getValue()).addAll(structuredValues.get(key.getValue()));
					}
				}
			}
		}
		return result;
	}

	/**
	 * Assign the objects from case mapping to a migration record Used for the
	 * migration when all conditions of a case are validated
	 *
	 * @param mc     the modelCase
	 * @param record The record to apply the modelCase to
	 */
	public void executeMappings(final ModelCase mc, final MigrationRecord record) {

		final Map<Object, LinkedList<String>> data = new HashMap<>();
		final Map<Object, LinkedList<String>> alternateData = new HashMap<>();

		for (final Mapping mapping : mc.getMappings()) {

			boolean isRelationship = mapping.getObject().getTarget() != null
					&& !mapping.getObject().getTarget().isEmpty();

			// Apply the current mapping for each single MetaGroup
			for (final MetaGroup metaGroup : record.getData()) {

				data.clear();
				alternateData.clear();

				// for each metadata of Metagroup
				for (final Entry<Metadata, LinkedList<String>> entry : metaGroup.getData().entrySet()) {
					final Metadata key = entry.getKey();

					// if the metadata of the Metagroup match with the metadata
					// of the mapping
					if (key.getValue().equals(mapping.getView().getMetadata().getValue())) {

						// the case of relationships
						if (isRelationship) {

							// => We must deal with multiple relationships !
							// because the (number of) data influences the way
							// we build the objects. The data dedicated to this
							// relationship should be based on the Targeted
							// entities and not the Source entity.

							// First, find the potential mapping that
							// corresponds to the target entity of the
							// relationship
							Mapping targetMapping = getTargetMapping(mc, mapping);
							if (targetMapping != null) {

								final Map<Object, LinkedList<String>> structuredValues = new HashMap<>();
								final String viewMetadata = targetMapping.getView().getMetadata().getValue();

								// Then browse each metagroup of the record to find those which should lead to
								// the target entity
								// (use the targetMapping for this check)
								for (final MetaGroup metaGroup2 : record.getData()) {
									structuredValues.clear();

									// Aggregates data from the metagroup into a HashMap of metadata and list of its
									// values in the record
									for (final Entry<Metadata, LinkedList<String>> entry6 : metaGroup2.getData()
											.entrySet()) {
										final Metadata mkeyt = entry6.getKey();
										final LinkedList<String> values = entry6.getValue();

										structuredValues.put(mkeyt.getValue(), new LinkedList<>());
										structuredValues.get(mkeyt.getValue()).addAll(values);
									}

									// If the metagroup should be analyzed (i.e., apply the functions)
									if (structuredValues.containsKey(viewMetadata)) {

										// Analyzes the metagroup (i.e., apply the functions)
										final List<String> temp = new LinkedList<>();
										for (final Function function : targetMapping.getView().getFunctions()) {
											final List<Object> tempResult = function.evaluateData(structuredValues);
											for (final Object object2 : tempResult) {
												temp.add((String) object2);
												//
											}
											structuredValues.get(viewMetadata).clear();
											structuredValues.get(viewMetadata).addAll(temp); // TODO: ça ajoute toutes
											// les données, pas que
											// les relator codes
											// (voir Relator.java)
											temp.clear();
										}

										// If the metadata still contains values (i.e., the functions are ok)
										if (!structuredValues.get(viewMetadata).isEmpty()) {

											if (!data.containsKey(key.getValue())) {
												data.put(key.getValue(), new LinkedList<>());
											}
											data.get(key.getValue()).add(String.valueOf(metaGroup2.getIdentifier()));

										}

										/*
										 * old version for (Iterator<Metadata> iterator3 = potentialMetadata
										 * .iterator(); iterator3 .hasNext();) { Metadata currentMetadata = (Metadata)
										 * iterator3 .next(); if (mkeyt.getValue().equals( currentMetadata.getValue()))
										 * { if (!data.containsKey(key .getValue())) { data.put( key.getValue(), new
										 * LinkedList<String>()); } data.get(key.getValue()) .add(String.valueOf(mgt
										 * .getIdentifier())); break; } }
										 */
									}

								}

							} /*
							 * System.out .println("No target metadata found for relationship target: " +
							 * m.getObject().getTarget());
							 */

							// the case of entities and attributes
						} else {
							data.put(key.getValue(), entry.getValue());
						}
					} else {
						// Not the Metadata required by the mapping
						// Not in the context of relationship
						// => We keep data of the MetaGroup which are not
						// required by the Mapping's View
						if (!isRelationship) {
							alternateData.put(key.getValue(), entry.getValue());
						}
					}
				}

				// Edit data according to the functions of the Mapping's View
				if (!isRelationship && !data.isEmpty()) {

					for (final Function function : mapping.getView().getFunctions()) {

						// Apply function on alternate data (i.e., data from the
						// same MetaGroup but not required by the mapping)
						function.evaluateData(alternateData);

						/*
						 * System.out.println("-- BEFORE FUNCTIONS");
						 * System.out.println("Case: "+mc.getIdentifier());
						 * System.out.println("MetaGroup: "+mg);
						 * System.out.println("Mapping: "+m.getIdentifier());
						 * System.out.println("Function: "+f); System.out.println("Data: "+data);
						 * System.out.println("Alternate Data: "+alternateData);
						 */

						// Apply function on data required by the mapping.
						// Note: Data is a map but in this context (i.e.,
						// attribute, entity) we only use one entry key.
						final LinkedList<String> temp = new LinkedList<>();
						for (final Object o : function.evaluateData(data)) {
							temp.add((String) o);
						}

						if (!mapping.getView().getFunctions().isEmpty()) {
							StringBuilder mid = new StringBuilder();
							for (final Function function2 : mapping.getView().getFunctions()) {
								mid.append(function2.getIdentifier());
							}
							if (data.get(mapping.getView().getMetadata().getValue() + mid) != null) {
								data.get(mapping.getView().getMetadata().getValue() + mid).clear();
							} else {
								data.put(mapping.getView().getMetadata().getValue() + mid, new LinkedList<>());
							}
							data.get(mapping.getView().getMetadata().getValue() + mid).addAll(temp);
						} else {
							if (data.get(mapping.getView().getMetadata().getValue()) != null) {
								data.get(mapping.getView().getMetadata().getValue()).clear();
							}
							data.get(mapping.getView().getMetadata().getValue()).addAll(temp);
						}

						/*
						 * System.out.println("-- AFTER FUNCTIONS");
						 * System.out.println("Case: "+mc.getIdentifier());
						 * System.out.println("MetaGroup: "+mg);
						 * System.out.println("Mapping: "+m.getIdentifier());
						 * System.out.println("Data: "+data);
						 * System.out.println("Alternate Data: "+alternateData);
						 */

						function.reset();
					}
				}

				// if (!data.isEmpty()) {
				// /*
				// * System.out.println("-- Mapping ---");
				// * System.out.println("Case: "+mc.getIdentifier());
				// * System.out.println("MetaGroup: "+mg);
				// * System.out.println("Mapping: "+m.getIdentifier());
				// * System.out.println("Data: "+data);
				// * System.out.println("Alternate Data: "+alternateData);
				// * System.out.println("-- --------------");
				// */
				// }

				// apply the mapping on the current metagroup

				applyMapping(mc, metaGroup, mapping, data, record);
			}
		}
	}

	@Nullable
	private static Mapping getTargetMapping(ModelCase mc, Mapping mapping) {
		Mapping targetMapping = null;
		for (final Mapping mapping2 : mc.getMappings()) {
			// look for other mappings
			if (!mapping2.getIdentifier().equals(mapping.getIdentifier())) {

				if (mapping2.getReference().startsWith(mapping.getObject().getTarget())
						&& mapping2.getObject() instanceof MigrationEntity) {

					targetMapping = mapping2;
				}
			}
		}
		return targetMapping;
	}

	private void createTheRelationshipIfPossible(String alias, Mapping m, MetaGroup mg, MigrationRecord record, String string){

		// Créer une relation pour chaque relator code
		ModelObject obj = configuration.getOutcoming().relationshipByAlias(alias, m.getObject().getSourceType(), m.getObject().getTargetType());
										
		if (obj != null){
			// On sait : m.getReference() + mg.getIdentifier() == identifiant de la source dans record.objects
			String referenceSource = m.getReference() + mg.getIdentifier();
			String sourceType = obj.getSourceType();
			// si liste vide alors pas source du bon type --> on abandonne
			boolean hasSource = !record.getObjects().stream()
				.filter(x -> x instanceof MigrationEntity && x.getReference().equals(referenceSource) && x.getType().equals(sourceType))
				.toList()
				.isEmpty();

			if(hasSource){
				//On sait : m.getReference() + mg.getIdentifier() == identifiant de la source dans record.objects
				String referenceTarget = m.getObject().getTarget() + string;
				String targetType = obj.getTargetType();
				// si liste vide alors pas source du bon type --> on abandonne
				boolean hasTarget = !record.getObjects().stream()
					.filter(x -> x instanceof MigrationEntity && x.getReference().equals(referenceTarget) && x.getType().equals(targetType))
					.toList()
					.isEmpty();

				//Si objTargets pas vide && objSources pas vide
				//  -> alors on crée la relation
				// sinon
				// 	abandon (pas de addObject, obj = null)
				if (hasTarget){
					obj.setReference(m.getReference() + mg.getIdentifier());
					obj.setTarget(m.getObject().getTarget() + string);

					record.addObject(obj);
				}
			}
		}

	}

	private MetaGroup getViewSourceMetagroup(Metadata viewSourceMetaData, Mapping m, MigrationRecord record, String string) {
		Optional<MetaGroup> mgSourceViewOpt = record.getData()
			.stream()
			.filter(mgSourceView -> mgSourceView.getIdentifier().equals(Integer.valueOf(string)))
			.findFirst();
		if (mgSourceViewOpt.isEmpty()) {
			logger.info("[COM3T] WARNING - Unable to find a view Source Metagroup value in mapping record.");
			return null;
		}
		return mgSourceViewOpt.get();
	}

	/**
	 * [Used in loop] Method that takes formated data (i.e. already processed by
	 * View's functions) from a MetaGroup to apply the mapping rules.
	 *
	 * @param mc     The current Case
	 * @param mg     The current MetaGroup
	 * @param m      The current Mapping
	 * @param data   The formatted data
	 * @param record The current record
	 */
	public void applyMapping(final ModelCase mc, final MetaGroup mg, final Mapping m,
							 final Map<Object, LinkedList<String>> data, final MigrationRecord record) {

		for (final Entry<Object, LinkedList<String>> entry : data.entrySet()) {
			final Object dkey = entry.getKey();
			final LinkedList<String> ls = entry.getValue();

			// System.out.println("----");

			// When we have mappings with Views using functions, we must filter all extra
			// data from initial metadata
			// Because the aggregation of data for the mapping is done at the entire
			// metagroup scope !
			boolean rightDataToUse = isRightDataToUse(m, dkey);

			if (rightDataToUse) {

				int dataElementCounter = 0;
				for (final String string : ls) {

					// construct the model object for the record
					ModelObject obj = configuration.getOutcoming().entity(m.getObject().getType());
					if (obj == null) {
						obj = configuration.getOutcoming().attribute(m.getObject().getType());
						if (obj == null) {

							// TODO: use parameter to choose which object type to take

							String type = "";

							if (m.getObject().getObjectDependsOnView()) {
								// TODO: we should check that the sourceType and the targetTyp associated with this relation is the same of its source and target 
								Metadata viewSourceMetaData =  m.getObject().getViewSource().getMetadata();
								MetaGroup mgSourceView = getViewSourceMetagroup(viewSourceMetaData, m, record, string);
								
								if(mgSourceView != null){
									for (String alias : mgSourceView.getData().get(viewSourceMetaData)) {
										createTheRelationshipIfPossible(alias, m , mg, record, string );
									}
								}
							} else {
								type = m.getObject().getType();

								obj = configuration.getOutcoming().relationship(type);
								// ok relationship
								obj.setReference(m.getReference() + mg.getIdentifier());
								obj.setTarget(m.getObject().getTarget() + string);

								if (obj.getIsLevel2()
										&& !string.equals(String.valueOf(mg.getIdentifier()))) {
									// System.out.println("Ok filter useless level 2 relationship");
									// System.out.println("d = "+d+" mg = "+mg.getIdentifier());
									obj = null;
								} else {
									// System.out.println("Mapping: "+m.getIdentifier());
									// System.out.println("Bloc of data: "+ls);
									// System.out.println("New relationship from: "+m.getReference()+
									// mg.getIdentifier()+" to:
									// "+m.getObject().getTarget() + d);
								}
							}

						} else {
							// ok attribute
							obj.setReference(m.getReference() + mg.getIdentifier());
							obj.setTarget(m.getReference());
							obj.setData(string);
							obj.setDomainIdentifier(m.getObject().getDomainIdentifier());
							obj.setIsDomainIdentifier(m.getObject().getIsDomainIdentifier());

						}
					} else {
						// ok entity

						obj.setReference(m.getReference() + mg.getIdentifier());

						// entities should have unique identifiers
						// TODO randPart is new! [To be tested]
						final String randPart = UUID.randomUUID().toString().replaceAll("-", "").substring(0, 6);
						final String finalId = clean(obj.getType() + mc.getIdentifier() + record.getIdentifier()
								+ randPart + mg.getIdentifier());

						// System.out.println("Create entity with reference: "+m.getReference() +
						// mg.getIdentifier()+" and identifier "+finalId);

						obj.setIdentifier(finalId);
					}

					if (!m.getObject().getObjectDependsOnView()) {
						// Dealing with multiple (same) metadata inside a single metagroup.
						if (m.getView().getMetadata().getMultiple()) {
							// Each equal metadata of the metagroup defines a distinct real-world object
							// Thus, we add the current data position to distinguish each element
							if (obj != null) {
								obj.setReference(obj.getReference() + dataElementCounter);
							}
						}
						record.addObject(obj);
						dataElementCounter++;
					}

					// if (obj != null) {
					// //use alternate URI if available
					// if (obj.getAlternateUri() != null && !obj.getAlternateUri().isEmpty()) {
					// obj.setUri(obj.getAlternateUri());
					// }
					// record.addObject(obj);
					// }


				}

				if (!mappingFrequency.containsKey(m.getIdentifier())) {
					mappingFrequency.put(m.getIdentifier(), 0);
				}
				mappingFrequency.put(m.getIdentifier(), mappingFrequency.get(m.getIdentifier()) + 1);

			}
		}

	}

	private static boolean isRightDataToUse(Mapping m, Object dkey) {
		boolean rightDataToUse = true;
		if (!m.getView().getFunctions().isEmpty()) {
			StringBuilder mid = new StringBuilder();
			for (final Function function : m.getView().getFunctions()) {
				mid.append(function.getIdentifier());
			}

			mid.insert(0, m.getView().getMetadata().getValue());
			if (!mid.toString().equals(dkey)) {
				rightDataToUse = false;
			}

		}
		return rightDataToUse;
	}

	// /**
	// * Deduplication process
	// *
	// * @param data
	// * @throws IOException
	// */
	// public void automatedNormalization(final List<MigrationEntity> data) throws
	// IOException {
	//
	// // TODO New test
	// // addSessionInfo(session, "MigrationStatus", "Deduplication of Places...");
	// // addSessionInfo(session, "MigrationState", "50");
	//
	// // COMMENTED BECAUSE: Process is too heavy right now
	//// logger.info("Deduplication of Works...");
	//// List<GroupOfEquivalence> workEq = WorkNormalization.normalize(data);
	//// workEq.stream().forEach(group -> computeEquivalences(group));
	//
	//// logger.info("Deduplication of Agents...");
	//// List<GroupOfEquivalence> agentEq = AgentNormalization.normalize(data);
	//// agentEq.parallelStream().forEach(group -> computeEquivalences(group));
	//
	//// logger.info("Deduplication of Places...");
	//// final List<GroupOfEquivalence> placeEq =
	// PlaceNormalization.normalize(data);
	//// placeEq.stream().forEach(group -> computeEquivalences(group));
	//
	// // addSessionInfo(session,"MigrationStatus","Deduplication of Work...");
	// // addSessionInfo(session,"MigrationState","60");
	//
	// // WORK
	// // List<GroupOfEquivalence> workEq = WorkNormalization.normalize(data);
	// // workEq.parallelStream().forEach(group -> computeEquivalences(group));
	//
	// // addSessionInfo(session,"MigrationStatus","Deduplication of
	// Expressions...");
	//
	// // EXPRESSION
	// // List<GroupOfEquivalence> exprEq = ExpressionNormalization.normalize(data);
	// // exprEq.parallelStream().forEach(group -> computeEquivalences(group));
	//
	// // PERSON
	// // List<GroupOfEquivalence> persEq =
	// // PersonNormalization.normalize(data);
	// // persEq.parallelStream().forEach(group -> computeEquivalences(group));
	//
	// /*
	// * // CORPORATE BODY List<GroupOfEquivalence> corpEq =
	// * CorporateBodyNormalization.normalize(data);
	// * corpEq.parallelStream().forEach(group -> addEquivalences(group)); //
	// CONCEPT
	// * List<GroupOfEquivalence> concEq = ConceptNormalization.normalize(data);
	// * concEq.parallelStream().forEach(group -> addEquivalences(group)); // PLACE
	// * List<GroupOfEquivalence> plEq = PlaceNormalization.normalize(data);
	// * plEq.parallelStream().forEach(group -> addEquivalences(group));
	// */
	//
	// // addSessionInfo(session, "MigrationState", "70");
	//
	// }

	// public void computeEquivalences(final GroupOfEquivalence groupOfEquivalence)
	// {
	// for (final String id : groupOfEquivalence.getIdentifiers()) {
	// equivalences.put(id, groupOfEquivalence.getUniqueIdentifier());
	// }
	// }

	public String clean(String dirty) {
		dirty = java.text.Normalizer.normalize(dirty, java.text.Normalizer.Form.NFKD); // replace accented
		if (dirty != null) {
			final char[] charfield = dirty.toCharArray();
			StringBuilder clean = new StringBuilder();
			for (final char element : charfield) {
				if (Character.isLetter(element)) {
					clean.append(element);
				} else if (Character.isDigit(element)) {
					clean.append(element);
				}
			}
			if (!clean.isEmpty()) {
				return clean.toString();
			} else {
				return dirty;
			}
		} else {
			return null;
		}
	}

	public String removeSuffix(final String dirty) {
		if (dirty != null && dirty.endsWith(")")
				&& dirty.contains("(")
				&& dirty.lastIndexOf("(") > 1) {
			return dirty.substring(0, dirty.lastIndexOf("(") - 1);
		} else {
			return dirty;
		}
	}

	/**
	 * Create a new identifier that incorporate the object type and one basic info
	 * Adds a random part of length 16
	 * It follows the pattern: [objType][baseInfo][rand]
	 *
	 * @param objType  the type of the object
	 * @param baseInfo the basic info (ex: title, author, etc)
	 * @return the new identifier
	 */
	private String createIdentifier(String objType, String baseInfo) {
		String normalizedInfo = StringUtils.normalizeSpace(baseInfo);
		String cleanedBaseInfo = java.text.Normalizer.normalize(normalizedInfo, Normalizer.Form.NFD)
				.replaceAll("[^a-zA-Z0-9]+", "");
		String di = StringUtils.lowerCase(cleanedBaseInfo);
		di = removeSuffix(di);
		if (di.length() > 983) {
			di = di.substring(0, 983);
		}
		String randPart = UUID.randomUUID().toString().replaceAll("-", "").substring(0, 16);
		return clean(objType + di) + randPart;
	}

	public void setDatabase(final Database database) {
		this.database = database;
	}

	public void setProject(final Project project) {
		this.project = project;
	}

	public void setEquivalences(final Map<String, String> equivalences) {
		this.equivalences = equivalences;
	}

	// public void setEntityFrequency(final Map<String, Integer> entityFrequency) {
	// this.entityFrequency = entityFrequency;
	// }
	//
	// public void setMappingFrequency(final Map<String, Integer> caseFrequency) {
	// this.mappingFrequency = caseFrequency;
	// }
}
