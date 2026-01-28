package com.senolys.com3t.migration.model.out;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.senolys.com3t.functional.CaseManagement;
import com.senolys.com3t.functional.ViewManagement;
import com.senolys.com3t.input.format.Metadata;
import com.senolys.com3t.input.specific.SpecificMetadataImpl;
import com.senolys.com3t.input.view.View;
import com.senolys.com3t.migration.model.Mapping;
import com.senolys.com3t.migration.model.Project;
import com.senolys.com3t.migration.model.condition.Condition;
import com.senolys.com3t.migration.service.Database;

/**
 * Used to build a Model Case using hard coded data
 * 
 * @author Joffrey
 *
 */
@JsonInclude(JsonInclude.Include.NON_DEFAULT)
@JsonPropertyOrder({"views", "mappings", "conditions"})
public class ModelCasePojoBuilder {

	@JsonIgnore
	private CaseManagement caseManager;
	@JsonIgnore
	private ViewManagement viewManager;

	/**
	 * The view used to for the specific case builder. One may map each used
	 * view by the metadata name or use a more specific name.
	 */
	@JsonIgnore
	private Map<String, View> indexedViews;
	
	private List<View> views = new ArrayList<>();
	private List<Mapping> mappings = new ArrayList<>();
	private List<Condition> conditions = new ArrayList<>();

	public ModelCasePojoBuilder(Database database, Project project) {

		caseManager = new CaseManagement(database);
		viewManager = new ViewManagement(database);
		indexedViews = new HashMap<String, View>();
		
		views = new ArrayList<View>();
		mappings = new ArrayList<Mapping>();
		conditions = new ArrayList<Condition>();
		
		initializeBasicViews(project);
	}
	
	
	
	public ModelCasePojoBuilder() {
		super();
	}



	public ModelCasePojoBuilder(CaseManagement caseManager, ViewManagement viewManager, Map<String, View> indexedViews,
			List<View> views, List<Mapping> mappings, List<Condition> conditions) {
		super();
		this.caseManager = caseManager;
		this.viewManager = viewManager;
		this.indexedViews = indexedViews;
		this.views = views;
		this.mappings = mappings;
		this.conditions = conditions;
	}



	public void initializeBasicViews(Project project){
		
		for (Iterator<Metadata> iterator = project.getMetadataRepository().getFields().iterator(); iterator.hasNext();) {
			Metadata meta = iterator.next();
			View v = new View(meta);
			indexedViews.put(meta.getValue(), v);
		}
		
		// Create additional views based on the specific metadata
		for(Metadata meta : SpecificMetadataImpl.getExtendedMetadata()){
			View v = new View(meta);
			indexedViews.put(meta.getValue(), v);
		}
	}

	public CaseManagement getCaseManager() {
		return caseManager;
	}

	public void setCaseManager(CaseManagement caseManager) {
		this.caseManager = caseManager;
	}

	public ViewManagement getViewManager() {
		return viewManager;
	}

	public void setViewManager(ViewManagement viewManager) {
		this.viewManager = viewManager;
	}

	public Map<String, View> getIndexedViews() {
		return indexedViews;
	}

	public void setIndexedViews(Map<String, View> views) {
		this.indexedViews = views;
	}

	public List<Mapping> getMappings() {
		return mappings;
	}

	public void setMappings(List<Mapping> mappings) {
		this.mappings = mappings;
	}

	public List<Condition> getConditions() {
		return conditions;
	}

	public void setConditions(List<Condition> conditions) {
		this.conditions = conditions;
	}

	public List<View> getViews() {
		return views;
	}

	public void setViews(List<View> views) {
		this.views = views;
	}

}
