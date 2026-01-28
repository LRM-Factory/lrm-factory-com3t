package com.senolys.com3t.migration.model;

import com.senolys.com3t.functional.ViewManagement;
import com.senolys.com3t.input.analysis.function.Function;
import com.senolys.com3t.input.view.View;
import com.senolys.com3t.migration.model.condition.Condition;
import com.senolys.com3t.migration.model.condition.ConditionRepository;
import com.senolys.com3t.migration.model.out.ModelObject;
import com.senolys.com3t.migration.model.v4.EntityModelVocabulary;
import com.senolys.com3t.migration.model.v4.RelationshipModelVocabulary;
import com.senolys.com3t.migration.service.Database;
import com.senolys.com3t.model.dto.Outcoming;
import lombok.Getter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Class to manage the migration model of a project.
 *
 * @author Joffrey
 */
public class ModelConfiguration {

	private static final Logger logger = LoggerFactory.getLogger(ModelConfiguration.class);

	private final Database database;

	private final Project project;

	@Getter
	private final Outcoming outcoming;

	@Getter
	private String json;

	@Getter
	private final List<String> unusedCasesRefs = new ArrayList<>();

	// Migration Model elements
	@Getter
	Map<String, ModelCase> cases = new HashMap<String, ModelCase>();
	@Getter
	Map<String, View> views = new HashMap<String, View>();
	@Getter
	Map<String, Function> functions = new HashMap<String, Function>();
	@Getter
	Map<String, Condition> conditions = new HashMap<String, Condition>();
	@Getter
	Map<String, Mapping> mappings = new HashMap<String, Mapping>();

	public ModelConfiguration(Database database, Project project, Outcoming outcoming) {
		super();
		this.database = database;
		this.project = project;
		this.outcoming = outcoming;
	}

	/**
	 * Initialize the POJOs of the migration model from database
	 */
	public void initialization() {

		ViewManagement vm = new ViewManagement(database);

		// Retrieve the system views linked to the project
		views.putAll(getViewsFromTheProject(vm));

		// Also manage the project's custom Views
		views.putAll(getCustomViewsFromTheProject(vm));

		// browse the cases (starting by root)
		Map<Integer, Map<String, List<String>>> level = new HashMap<Integer, Map<String, List<String>>>();
		// Map<Integer,Map<String,List<String>>> temp = new
		// HashMap<Integer,Map<String,List<String>>>();
		Integer depth = 0;

		ModelCase root = new ModelCase(ModelCaseType.SYSTEM);
		root.setIdentifier("root");
		cases.put(root.getIdentifier(), root);
		level.put(depth, new HashMap<String, List<String>>());

		// save child data according to graph depth and parent
		// (for root its simple cause it is lonely parent)
		Set<String> data = database.getStorage().getChilds(
				EntityModelVocabulary.CASE.name(), root.getIdentifier(),
				RelationshipModelVocabulary.HAS_CHILD.name());

		for (String sd : data) {
			if (!level.get(depth).containsKey(root.getIdentifier())) {
				level.get(depth).put(root.getIdentifier(),
						new ArrayList<String>());
			}
			level.get(depth).get(root.getIdentifier()).add(sd);
		}

		if (!level.isEmpty()) {
			do {
				// new level
				depth = depth + 1;
				level.put(depth, new HashMap<String, List<String>>());

				for (Map.Entry<String, List<String>> entry : level.get(depth - 1).entrySet()) {
					String parent = entry.getKey(); // the parent
					List<String> value = entry.getValue(); // children

					// list children of the current parent
					for (String child : value) {
						// activate the (child) case
						Boolean b = buildCase(parent, child,
								project.getIdentifier());

						if (b) { // the child case is activated (i.e., at least
							// one condition match with database)
							// prepare its next children
							Set<String> temp = database.getStorage().getChilds(
									EntityModelVocabulary.CASE.name(),
									child,
									RelationshipModelVocabulary.HAS_CHILD
											.name());

							logger.debug("Childs of the case: "+child+" : "+temp);

							level.get(depth)
									.put(child, new ArrayList<String>());
							level.get(depth).get(child).addAll(temp);
						} else {
							unusedCasesRefs.add(child);
							logger.info("Impossible to build the case: {}", child);
						}
					}
				}
			} while (!level.get(depth).isEmpty());
		}

	}

	public Boolean buildCase(String parent, String child,
			String projectIdentifier) {

		logger.debug("Build case: "+child);

		ViewManagement vm = new ViewManagement(database);

		// conditions from the database
		Set<String> conds = database.getStorage().getChilds(
				EntityModelVocabulary.CASE.name(), child,
				RelationshipModelVocabulary.HAS_CONDITION.name());

		// conditions linked to the project
		Set<String> pconds = database.getStorage().getChilds(
				EntityModelVocabulary.PROJECT.name(), projectIdentifier,
				RelationshipModelVocabulary.HAS_ENABLED_CONDITION.name());

		// intersection of conds and pconds
		Set<String> enabledConds = conds.stream()
				.filter(pconds::contains)
				.collect(Collectors.toSet());

		// for each enabled conditions from database
		if (!enabledConds.isEmpty()) {

			ModelCase mc = new ModelCase();
			mc.setIdentifier(child);

			// manage the type of ModelCase (provided by the system or by the
			// user)
			String type = database.getStorage()
					.getProperties(child, EntityModelVocabulary.CASE.name())
					.get("type");
			if (type != null) {
				mc.setType(ModelCase.buildTypeFromName(type));
			}

			// 1°) make a link to the parent
			ModelCase pr = cases.get(parent);
			if (pr != null) {
				pr.getChilds().add(mc);
			} else {
				logger.warn("This shouldn't be possible: {} !!!", parent);
			}

			// 2°) manage the conditions of the case
			for (String cond : enabledConds) {
				Map<String, String> condProps = database.getStorage()
						.getProperties(cond,
								EntityModelVocabulary.CONDITION.name());

				Condition condition = buildOrGetCondition(cond, mc, condProps.get("group"), vm);
				// add the instance condition to the case
				mc.getConditions().add(condition);
			}

			// 3°) manage the mappings of the case

			Set<String> maps = database.getStorage().getChilds(
					EntityModelVocabulary.CASE.name(), child,
					RelationshipModelVocabulary.HAS_MAPPING.name());

			// conditions linked to the project
			Set<String> pmaps = database.getStorage().getChilds(
					EntityModelVocabulary.PROJECT.name(), projectIdentifier,
					RelationshipModelVocabulary.HAS_ENABLED_MAPPING.name());

			// intersection of maps and pmaps
			Set<String> enabledMaps = maps.stream()
					.filter(pmaps::contains)
					.collect(Collectors.toSet());

			for (String map : enabledMaps) {
				Map<String, String> mapProps = database.getStorage()
						.getProperties(map,
								EntityModelVocabulary.MAPPING.name());

				// construct as POJO the mapping
				Mapping mapping = buildOrGetMapping(map, mapProps, mc, vm);
				mc.getMappings().add(mapping);
			}
			cases.put(child, mc);
		}
		return !enabledConds.isEmpty();
	}

	/**
	 * Build or Get a mapping from its ID (add it to the mappings class property if
	 * built)
	 *
	 * @param map      The map id
	 * @param mapProps the props
	 * @param mc       the Model case
	 * @param vm       the viewManagement
	 * @return the mapping
	 */
	private Mapping buildOrGetMapping(String map, Map<String, String> mapProps, ModelCase mc, ViewManagement vm) {
		// construct as POJO the condition
		if (mappings.containsKey(map)) {
			return mappings.get(map);
		} else {
			return buildMapping(map, mapProps, mc, vm);
		}
	}

	/**
	 * Build a mapping from its ID and <b>add it to the mappings class property</b>
	 * 
	 * @param map      The map id
	 * @param mapProps the props
	 * @param mc       the Model case
	 * @param vm       the viewManagement
	 * @return the mapping
	 */
	private Mapping buildMapping(String map, Map<String, String> mapProps, ModelCase mc, ViewManagement vm) {
		Mapping mapping = null;
		String dObject = mapProps.get("object");
		String dRef = mapProps.get("reference");
		String dTar = mapProps.get("target");
		String dIsDomainIdentifier = mapProps.get("isDomainIdentifier");
		String dDomainIdentifier = mapProps.get("domainIdentifier");
		String dObjectDependsOnView = mapProps.get("objectDependsOnView");
		if (dObject != null && dRef != null) {
			ModelObject object = outcoming.getObjectFromName(dObject); // seul rend le fichier rdf/xml tout plat
			if (object != null) {

				object.setReference(dRef);
				object.setTarget(dTar);
				object.setIsDomainIdentifier(Boolean.parseBoolean(dIsDomainIdentifier));
				object.setObjectDependsOnView(Boolean.parseBoolean(dObjectDependsOnView));

				if (!dDomainIdentifier.isEmpty()) {
					object.setDomainIdentifier(dDomainIdentifier);
				}

				// Get the viewSource from object if applicable
				View viewSource = null;
				if (object.getObjectDependsOnView()) {
					Set<String> mViews = database
							.getStorage()
							.getChilds(
									EntityModelVocabulary.MAPPING.name(),
									map,
									RelationshipModelVocabulary.HAS_VIEW_SOURCE.name());
					viewSource = getViewFormFirstInList(mViews, vm);
					if (viewSource != null) {
						object.setViewSource(viewSource);
					}
				}

				// get the view from database
				Set<String> mViews = database
						.getStorage()
						.getChilds(
								EntityModelVocabulary.MAPPING.name(),
								map,
								RelationshipModelVocabulary.HAS_VIEW.name());
				View view = getViewFormFirstInList(mViews, vm);

				mapping = new Mapping(dRef);
				mapping.setView(view);
				mapping.setObject(object);
				mapping.setModelCase(mc);
				mappings.put(mapping.getIdentifier(), mapping);
			}
		} else {
			System.out.println("Mapping elements are null");
		}
		return mapping;
	}

	/**
	 * Build or Get a condition from its ID (add it to the conditions class property
	 * if built)
	 * 
	 * @param cond  the condition id
	 * @param mc    the modelcase
	 * @param group the group
	 * @param vm    the view management
	 * @return the condition
	 */
	private Condition buildOrGetCondition(String cond, ModelCase mc, String group, ViewManagement vm) {
		// construct as POJO the condition
		if (conditions.containsKey(cond)) {
			return conditions.get(cond);
		} else {
			return buildCondition(cond, mc, group, vm);
		}
	}

	/**
	 * Build a condition from its ID and add it to the conditions class property
	 * 
	 * @param cond  the condition id
	 * @param mc    the modelcase
	 * @param group the group
	 * @param vm    the view management
	 * @return the condition
	 */
	private Condition buildCondition(String cond, ModelCase mc, String group, ViewManagement vm) {
		// build the condition

		// get the view from database
		View v = getViewOfConditionFromDatabase(cond, vm);

		// get the operator from database
		Function operator = getOperatorFromDatabase(cond);

		// get the test from database
		Function test = getTestFromDatabase(cond);

		// build the condition
		// String refGroup = condProps.get("group");

		// TODO add the condition's group management on modeling web template !

		Condition condition = new Condition();
		condition.setView(v);
		condition.setOperator(operator);
		condition.setTest(test);
		condition.setModelCase(mc);
		condition.setGroup(group);

		if (condition.isComplete()) {
			conditions.put(cond, condition);
			return condition;
		} else {
			System.out.println("Impossible to build the condition from database: " + condition);
		}
		return null;
	}

	private Function getOperatorFromDatabase(String conditionId) {
		Set<String> cOp = database.getStorage().getChilds(
				EntityModelVocabulary.CONDITION.name(), conditionId,
				RelationshipModelVocabulary.HAS_OPERATOR.name());

		return getElementOrBuild(cOp, functions, ConditionRepository::buildOperatorFromName);
	}

	private Map<String, View> createMapOfViewsFromIds(Set<String> ids, ViewManagement vm) {
		View pv = null;
		Map<String, View> newViews = new HashMap<>();
		for (String id : ids) {
			if (views.containsKey(id)) {
				pv = views.get(id);
			} else {
				pv = vm.buildView(id, project);
			}
			views.put(pv.getIdentifier(), pv);
		}
		return newViews;
	}

	private View getViewOfConditionFromDatabase(String conditionId, ViewManagement vm) {
		Set<String> cViews = database.getStorage().getChilds(
				EntityModelVocabulary.CONDITION.name(), conditionId,
				RelationshipModelVocabulary.HAS_VIEW.name());

		return getElementOrBuild(cViews, views, (id) -> vm.buildView(id, project));
	}

	private Map<String, View> getViewsFromTheProject(ViewManagement vm) {
		Set<String> cViews = database.getStorage().getChilds(
				EntityModelVocabulary.PROJECT.name(), project.getIdentifier(),
				RelationshipModelVocabulary.HAS_VIEW.name());
		return createMapOfViewsFromIds(cViews, vm);
	}

	private Map<String, View> getCustomViewsFromTheProject(ViewManagement vm) {
		Set<String> pViews = database.getStorage().getChilds(
				EntityModelVocabulary.PROJECT.name(), project.getIdentifier(),
				RelationshipModelVocabulary.HAS_ENABLED_VIEW.name());
		return createMapOfViewsFromIds(pViews, vm);
	}

	/**
	 * Given a list of ids of elements {@code T}, get the first element and try to
	 * fetch it from the
	 * {@code HashMap} {@code reference}. If the element is not found, it then
	 * created using the builder provided
	 * and appends it to the reference
	 * 
	 * @param ids       a list of the object id
	 * @param reference the list to compare it to
	 * @param builder   the function that takes a string as input and sends back the
	 *                  newly created object T
	 * @return the element
	 * @param <T> the type of object
	 */
	private <T> T getElementOrBuild(
			Set<String> ids,
			Map<String, T> reference,
			java.util.function.Function<String, T> builder) {
		T element;
		for (String id : ids) {
			if (reference.containsKey(id)) {
				return reference.get(id);
			} else {
				element = builder.apply(id);
				reference.put(id, element);
				return element;
			}
		}
		return null;
	}

	private View getViewFormFirstInList(Set<String> ids, ViewManagement vm) {
		return getElementOrBuild(ids, views, (id) -> vm.buildView(id, project));
	}

	private Function getTestFromDatabase(String conditionId) {
		Set<String> cTest = database.getStorage().getChilds(
				EntityModelVocabulary.CONDITION.name(), conditionId,
				RelationshipModelVocabulary.HAS_TEST.name());

		return getElementOrBuild(cTest, functions, ConditionRepository::buildTestFromName);
	}

	// public static String getObjectAsJson(Object o) {
	// ObjectMapper objectMapper = new ObjectMapper();
	// objectMapper.configure(SerializationFeature.INDENT_OUTPUT, true);
	// StringWriter string = new StringWriter();
	// try {
	// objectMapper.writeValue(string, o);
	// } catch (IOException e) {
	// logger.info(e.getMessage());
	// }
	// return string.toString();
	// }

	public void setViews(Map<String, View> views) {
		this.views = views;
	}

	public void setFunctions(Map<String, Function> functions) {
		this.functions = functions;
	}

	public void setConditions(Map<String, Condition> conditions) {
		this.conditions = conditions;
	}

	public void setMappings(Map<String, Mapping> mappings) {
		this.mappings = mappings;
	}

	public void setJson(String json) {
		this.json = json;
	}

}
