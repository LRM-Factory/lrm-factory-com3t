package com.senolys.com3t.migration.model.out;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.core.exc.StreamReadException;
import com.fasterxml.jackson.databind.DatabindException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.senolys.com3t.functional.CaseManagement;
import com.senolys.com3t.input.format.Metadata;
import com.senolys.com3t.input.view.View;
import com.senolys.com3t.migration.model.Mapping;
import com.senolys.com3t.migration.model.ModelCase;
import com.senolys.com3t.migration.model.ModelCaseType;
import com.senolys.com3t.migration.model.Project;
import com.senolys.com3t.migration.model.condition.Condition;
import com.senolys.com3t.migration.model.system.CaseBuilderDTO;
import com.senolys.com3t.migration.model.system.CaseBuilderElement;
import com.senolys.com3t.migration.model.system.CaseModelDTO;
import com.senolys.com3t.migration.model.v4.EntityModelVocabulary;
import com.senolys.com3t.migration.service.Database;

/**
 * Class used to automatically deploy the system migration model
 * 
 * @author Joffrey
 *
 */
public class MockMigrationModel {

	@JsonIgnore
	private Project project;

	private Database database;

	private List<ModelCase> cases = new ArrayList<ModelCase>();

	private Map<String, List<String>> relationships = new HashMap<String, List<String>>();

	public MockMigrationModel(Project project, Database database) {
		super();
		this.database = database;
		this.project = project;
	}

	public void createModel(File model) throws IOException {

		this.database.getStorage().entity(EntityModelVocabulary.SYSTEM.name(), "system");
		root();

		// Load model from JSON
		ObjectMapper mapper = new ObjectMapper();
		CaseModelDTO modelDTO = mapper.readValue(model, CaseModelDTO.class);

		for (CaseBuilderDTO builder : modelDTO.getBuilders()) {

			// Processes to sync the case element with database
			ModelCasePojoBuilder mcb = new ModelCasePojoBuilder(database, project);

			// create the case
			ModelCase mcase = mcb.getCaseManager().addCaseToDatabase(builder.getReference(), ModelCaseType.SYSTEM, builder.getParent());

			// Call the inherited builder pojo used to create the case elements
			mcb.setViews(new ArrayList<>(mcb.getIndexedViews().values())); // generic Views
			mcb.getViews().addAll(builder.getBuilder().getViews()); // custom views

			mcb.setConditions(builder.getBuilder().getConditions());
			mcb.setMappings(builder.getBuilder().getMappings());

			cases.add(mcase);
			if (!relationships.containsKey(builder.getParent())) {
				relationships.put(builder.getParent(), new ArrayList<String>());
			}
			relationships.get(builder.getParent()).add(mcase.getIdentifier());

			// update the database
			updateDatabase(mcb, mcase);

		}

	}

	public void root() {
		CaseManagement cm = new CaseManagement(database);
		cm.addCaseToDatabase("root", ModelCaseType.SYSTEM, null);
	}

	/**
	 * Pattern Publication. Used to manage the record publication information at Manifestation level
	 */
//	public void createCase(String reference, String parent, CaseBuilderElement element) {
//
//		// Processes to sync the case element with database
//		ModelCasePojoBuilder mcb = new ModelCasePojoBuilder(database, project);
//
//		// create the case
//		ModelCase mcase = mcb.getCaseManager().addCaseToDatabase(reference, ModelCaseType.SYSTEM, parent);
//
//		// Call the inherited builder pojo used to create the case elements
//		element.manageViews(mcb, project);
//		mcb.setViews(new ArrayList<View>(mcb.getIndexedViews().values()));
//
//		element.manageConditions(mcb, mcase);
//		element.manageMappings(mcb, mcase);
//
//		cases.add(mcase);
//		if (!relationships.containsKey(parent)) {
//			relationships.put(parent, new ArrayList<String>());
//		}
//		relationships.get(parent).add(mcase.getIdentifier());
//
//		// update the database
//		updateDatabase(mcb, mcase);
//	}

	public CaseBuilderDTO exportCase(String reference, String parent, CaseBuilderElement element) {

		CaseBuilderDTO dto = new CaseBuilderDTO();

		// Processes to sync the case element with database
		ModelCasePojoBuilder mcb = new ModelCasePojoBuilder(database, project);
		mcb.setViews(new ArrayList<View>());

		System.out.println("------");
		System.out.println("case: " + reference + " - initial views : " + mcb.getViews().size());
		System.out.println("case: " + reference + " - initial indexed views : " + mcb.getIndexedViews().size());

		// create the case
		ModelCase mcase = mcb.getCaseManager().addCaseToDatabase(reference, ModelCaseType.SYSTEM, parent);

		// Call the inherited builder pojo used to create the case elements
		element.manageViews(mcb, project);

		Set<String> knownMetadata = new HashSet<String>();
		for (Iterator<Metadata> iterator = project.getMetadataRepository().getFields().iterator(); iterator.hasNext();) {
			Metadata meta = iterator.next();
			knownMetadata.add(meta.getValue());
		}

		for (Map.Entry<String, View> entry : mcb.getIndexedViews().entrySet()) {

			if (!knownMetadata.contains(entry.getKey())) {
				mcb.getViews().add(entry.getValue());
			}

		}

		System.out.println("case: " + reference + " - finish indexed views : " + mcb.getIndexedViews().size());
		System.out.println("case: " + reference + " - finish : " + mcb.getViews().size());

		element.manageConditions(mcb, mcase);
		element.manageMappings(mcb, mcase);

		dto.setReference(reference);
		dto.setParent(parent);
		dto.setBuilder(mcb);

		return dto;
	}

	/**
	 * Update database with case components
	 * 
	 * @param mcb
	 * @param mcase
	 */
	public void updateDatabase(ModelCasePojoBuilder mcb, ModelCase mcase) {

		// add first the views in database
		for (Iterator<View> iterator = mcb.getViews().iterator(); iterator.hasNext();) {
			View cv = iterator.next();
			mcb.getViewManager().updateDatabase(cv);
		}

		// add the conditions to the case
		for (Iterator<Condition> iterator = mcb.getConditions().iterator(); iterator.hasNext();) {
			Condition c = iterator.next();
			mcase.getConditions().add(c);
		}

		// add the mappings to the case
		for (Iterator<Mapping> iterator = mcb.getMappings().iterator(); iterator.hasNext();) {
			Mapping m = iterator.next();
			mcase.getMappings().add(m);
		}
		mcb.getCaseManager().updateDatabase(mcase);

	}

	public Database getDatabase() {
		return database;
	}

	public void setDatabase(Database database) {
		this.database = database;
	}

	public Project getProject() {
		return project;
	}

	public void setProject(Project project) {
		this.project = project;
	}

	public List<ModelCase> getCases() {
		return cases;
	}

	public void setCases(List<ModelCase> cases) {
		this.cases = cases;
	}

	public Map<String, List<String>> getRelationships() {
		return relationships;
	}

	public void setRelationships(Map<String, List<String>> relationships) {
		this.relationships = relationships;
	}

	@Override
	public String toString() {
		return "MockMigrationModel{" +
				"project=" + project +
				", database=" + database +
				", number of cases=" + cases.size() +
				", number of relationships=" + relationships.size() +
				'}';
	}
}
