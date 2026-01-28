package com.senolys.com3t.functional;

import com.senolys.com3t.input.analysis.core.Statistics;
import com.senolys.com3t.input.analysis.core.StatisticsVocabulary;
import com.senolys.com3t.input.analysis.metadata.RequirementStatistics;
import com.senolys.com3t.input.format.Metadata;
import com.senolys.com3t.input.pattern.PatternStatistics;
import com.senolys.com3t.input.view.View;
import com.senolys.com3t.io.*;
import com.senolys.com3t.migration.model.*;
import com.senolys.com3t.migration.model.condition.Condition;
import com.senolys.com3t.migration.model.condition.ConditionRepository;
import com.senolys.com3t.migration.model.v4.EntityModelVocabulary;
import com.senolys.com3t.migration.model.v4.RelationshipModelVocabulary;
import com.senolys.com3t.migration.service.Database;
import com.senolys.com3t.model.dto.*;
import com.senolys.com3t.storage.elastic.ElasticRecord;
import com.senolys.com3t.storage.elastic.ElasticSubfield;

import lombok.Getter;

import org.apache.commons.lang3.tuple.Pair;
import org.jetbrains.annotations.NotNull;

import java.util.*;
import java.util.Map.Entry;

import com.senolys.com3t.storage.elastic.ElasticDatafield;

public class ProjectManagement {

	@Getter
	private Database database;

	private Outcoming outcoming;

	public ProjectManagement(Database database, Outcoming outcoming) {
		super();
		this.database = database;
		this.outcoming = outcoming;
	}

	public ProjectManagement(Database d) {
		super();
		this.database = d;
	}

	/**
	 * @param p
	 * @param request
	 * @return The identifier of the new case
	 */
	public String addCaseFromExternalRequest(Project p, CaseRequest request) {

		// manage the new case
		CaseManagement cm = new CaseManagement(database);
		ModelCase mcase = cm.addCaseToDatabase(
				request.getReference() + p.getIdentifier(),
				ModelCaseType.CUSTOM, request.getParent());

		// Prepare the creation of the specialized condition (for the new case)
		ConditionRequest cRequest = new ConditionRequest();
		cRequest.setOperator(request.getOperator());
		cRequest.setTest(request.getTest());
		cRequest.setView(request.getView());
		cRequest.setModelCaseIdentifier(mcase.getIdentifier());

		// System.out.println("Condition request for case creation: ");
		// System.out.println(cRequest);

		this.addConditionFromExternalRequest(p, cRequest);

		return mcase.getIdentifier();
	}

	public void addConditionFromExternalRequest(Project p,
			ConditionRequest request) {

		String identifier = Condition.computeIdentifier(request);

		// check if the condition already exists
		if (database.getStorage().entity(
				EntityModelVocabulary.CONDITION.name(), identifier)) {

			// if the condition is new let's update it in database
			CaseManagement cm = new CaseManagement(database);
			Condition c = new Condition();
			c.setView(p.getConfiguration().getViews().get(request.getView()));
			c.setOperator(ConditionRepository.buildOperatorFromName(request
					.getOperator()));
			c.setTest(ConditionRepository.buildTestFromName(request.getTest()));
			c.setModelCase(p.getConfiguration().getCases()
					.get(request.getModelCaseIdentifier()));
			c.setIdentifier(identifier);
			cm.addConditionToCase(c, request.getModelCaseIdentifier());
		}

		// connect the condition to the project
		database.getStorage().replaceRelationship(
				EntityModelVocabulary.PROJECT.name(), p.getIdentifier(),
				EntityModelVocabulary.CONDITION.name(), identifier,
				RelationshipModelVocabulary.HAS_DISABLED_CONDITION.name(),
				RelationshipModelVocabulary.HAS_ENABLED_CONDITION.name(), 0);

		// connect the condition to the case
		database.getStorage().relationship(EntityModelVocabulary.CASE.name(),
				request.getModelCaseIdentifier(),
				EntityModelVocabulary.CONDITION.name(), identifier,
				RelationshipModelVocabulary.HAS_CONDITION.name(), 0);

	}

	public void addMappingFromExternalRequest(Project p, MappingRequest request) {

		String identifier = Mapping.computeIdentifier(request);

		// check if the mapping already exists
		if (database.getStorage().entity(EntityModelVocabulary.MAPPING.name(),
				identifier)) {

			// if the mapping is new let's update it in database
			CaseManagement cm = new CaseManagement(database);
			Mapping m = new Mapping(request.getReference());
			m.setView(p.getConfiguration().getViews().get(request.getView()));
			m.setObject(outcoming.getObjectFromName(request
					.getElement()));
			m.setReference(request.getReference());
			m.setModelCase(p.getConfiguration().getCases()
					.get(request.getModelCaseIdentifier()));
			m.setIdentifier(identifier);
			cm.addMappingToCase(m, request.getModelCaseIdentifier());
		}

		// connect the mapping to the project
		database.getStorage().replaceRelationship(
				EntityModelVocabulary.PROJECT.name(), p.getIdentifier(),
				EntityModelVocabulary.MAPPING.name(), identifier,
				RelationshipModelVocabulary.HAS_DISABLED_MAPPING.name(),
				RelationshipModelVocabulary.HAS_ENABLED_MAPPING.name(), 0);

		// connect the mapping to the case
		database.getStorage().relationship(EntityModelVocabulary.CASE.name(),
				request.getModelCaseIdentifier(),
				EntityModelVocabulary.MAPPING.name(), identifier,
				RelationshipModelVocabulary.HAS_MAPPING.name(), 0);

	}

	public void disableConditionFromExternalRequest(Project p,
			ConditionDisableRequest request) {

		database.getStorage().replaceRelationship(
				EntityModelVocabulary.PROJECT.name(), p.getIdentifier(),
				EntityModelVocabulary.CONDITION.name(),
				request.getIdentifier(),
				RelationshipModelVocabulary.HAS_ENABLED_CONDITION.name(),
				RelationshipModelVocabulary.HAS_DISABLED_CONDITION.name(), 0);
	}

	public void disableMappingFromExternalRequest(Project p,
			MappingDisableRequest request) {

		database.getStorage().replaceRelationship(
				EntityModelVocabulary.PROJECT.name(), p.getIdentifier(),
				EntityModelVocabulary.MAPPING.name(), request.getIdentifier(),
				RelationshipModelVocabulary.HAS_ENABLED_MAPPING.name(),
				RelationshipModelVocabulary.HAS_DISABLED_MAPPING.name(), 0);
	}

	public void updateConfiguration(Project p) {
		ModelConfiguration configuration = new ModelConfiguration(database, p, outcoming);
		configuration.initialization();
		p.setConfiguration(configuration);
	}

	public List<View> getNonMappedViews(Project p) {

		List<View> result = new ArrayList<View>();

		if (p.getConfiguration() != null) {

			for (Iterator<View> iterator = p.getConfiguration().getViews()
					.values().iterator(); iterator.hasNext();) {
				View view = iterator.next();
				Boolean found = false;

				for (Iterator<Mapping> iterator2 = p.getConfiguration()
						.getMappings().values().iterator(); iterator2.hasNext();) {
					Mapping m = iterator2.next();
					if (m.getView().getMetadata().getValue()
							.equals(view.getMetadata().getValue())) {
						found = true;
						break;
					}
				}
				if (!found) {
					result.add(view);
				}
			}

		}

		return result;
	}

	@SuppressWarnings({ "rawtypes", "unchecked" })
	public Message initializeProjectInDatabase(Project p) {

		// Save the initial informations about the project

		if (database.getStorage() != null) {

			database.getStorage().entity(EntityModelVocabulary.PROJECT.name(), p.getIdentifier());
			Pair[] props = { Pair.of("name", p.getName()) };

			database.getStorage().properties(
					EntityModelVocabulary.PROJECT.name(), p.getIdentifier(),
					props);

			// compute & save information about the catalog
			p.getCatalog().analyzeMetadata();
			Map<String, View> views = p.getCatalog().analyzeInstance();

			ViewManagement vm = new ViewManagement(database);
			for (Iterator iterator = views.values().iterator(); iterator
					.hasNext();) {
				View v = (View) iterator.next();
				vm.updateDatabase(v, p);
			}

			// System.out.println("Ok view management");

			// map the project to existing conditions
			ConditionManagement cm = new ConditionManagement(database);
			@SuppressWarnings("unused")
			Set<String> conds = cm.linkConditionsToProject(new ArrayList(views.values()), p.getIdentifier());

			// System.out.println("conds: "+conds);

			// System.out.println("Ok condition management");

			// read all cases to link the related mappings to the project
			CaseManagement cam = new CaseManagement(database);
			cam.browseCasesForActivation(new ArrayList(views.values()), p);

			// System.out.println("Ok case management");

			// detect the views (the metadata) that are not already mapped
			for (View v : views.values()) {
				if (p.getMappedViews().contains(v.getMetadata().getValue())) {
					p.getCatalog().getAnalysis().getMappedViews()
							.add(v.getMetadata().getValue());
				} else if (!v.getMetadata().isIgnorable()) {
					p.getCatalog().getAnalysis().addNonMappedView(v.getMetadata());
				}
			}

			// generates the statistics
			//generateStatistics(p);

			return new Message("Project: " + p.getIdentifier() + " has been successfully initialized!",
					"Your can now explore the analysis result and move to the migration step.",
					MessageType.SUCCESS);

		} else {
			return new Message("Error while creating the project",
					"The database has (perhaps) not been initialized properly",
					MessageType.ERROR);
		}

	}

	/**
	 * Generates and stores statistics for a project using pre-calculated statistics from RecordStatisticService
	 * This method avoids memory issues by accepting already processed statistics instead of processing all records in memory
	 * 
	 * @param p The project
	 * @param preCalculatedStatistics Pre-calculated statistics from RecordStatisticService
	 */
	public void generateStatistics(@NotNull Project p, Map<StatisticsVocabulary, List<Statistics>> preCalculatedStatistics) {
		// save statistics in database
        for (List<Statistics> sts : preCalculatedStatistics.values()) {
            for (Statistics st : sts) {
                database.getStorage().entity(
                        EntityModelVocabulary.STATISTICS.name(),
                        st.getIdentifier());
                @SuppressWarnings("rawtypes")
                Pair[] props = {Pair.of("title", st.getTitle()),
                        Pair.of("name", st.getName()),
                        Pair.of("value", st.getValue()),
                        Pair.of("level", st.getLevel()),
                        Pair.of("type", st.getType().name()),
                        Pair.of("description", st.getDescription())};
                database.getStorage().properties(
                        EntityModelVocabulary.STATISTICS.name(),
                        st.getIdentifier(), props);

                database.getStorage().relationship(
                        EntityModelVocabulary.PROJECT.name(),
                        p.getIdentifier(),
                        EntityModelVocabulary.STATISTICS.name(),
                        st.getIdentifier(),
                        RelationshipModelVocabulary.HAS_STATISTICS.name(), 0);
            }
        }

		p.setStatistics(preCalculatedStatistics);
	}

	public Collection<RecordSetDataStat> getDataComposition(Map<String, RecordSetDataStat> mappedStats) {
		return mappedStats.values().stream().sorted(Comparator.comparing(RecordSetDataStat::getCode)).toList();
	}

	public void setDatabase(Database database) {
		this.database = database;
	}
}
