package com.senolys.com3t.functional;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.apache.commons.lang3.tuple.Pair;

import com.senolys.com3t.input.analysis.function.Function;
import com.senolys.com3t.input.analysis.function.FunctionRepository;
import com.senolys.com3t.input.format.Metadata;
import com.senolys.com3t.input.view.View;
import com.senolys.com3t.io.FunctionRequest;
import com.senolys.com3t.io.ViewDisableRequest;
import com.senolys.com3t.io.ViewRequest;
import com.senolys.com3t.migration.model.Project;
import com.senolys.com3t.migration.model.v4.EntityModelVocabulary;
import com.senolys.com3t.migration.model.v4.RelationshipModelVocabulary;
import com.senolys.com3t.migration.service.Database;

/**
 * Dedicated to manage the views from the marc analysis module. At construct
 * time, the class aggregates all existing views in database
 * 
 * @author Joffrey
 *
 */
public class ViewManagement {

	private Database database;

	public ViewManagement(Database d) {
		super();
		this.database = d;
	}

	public View buildFromExternalData(String id, Project p, Boolean isProject) {
		
		if (id != null) {
			String[] alldata = id.split("::");
			if (alldata.length > 0) {
				String meta = alldata[0];
				if(isProject){
					meta = meta.replaceFirst(p.getIdentifier(), "");
				}
				Metadata m = p.getMetadataRepository().getMetadataFromName(meta);
				if(m != null){
					View v = new View(m);
					return v;
				}else{
					System.out.println("Impossible to create the Metadata from String "+meta);
					return null;
				}
			}
		}
		return null;
	}

	public View buildView(String dView, Project project) {

		View v = null;
		// build the view
		
		Boolean isProject = false;
		if(dView.startsWith(project.getIdentifier())){
			isProject = true;
		}
		
		v = buildFromExternalData(dView, project, isProject);
		if (v != null) {

			// build the functions
			LinkedList<String> dFuncs = database.getStorage().getOrderedChilds(
					EntityModelVocabulary.VIEW.name(), dView,
					RelationshipModelVocabulary.HAS_FUNCTION.name());

			// System.out.println("Found "+dFuncs.size()+" functions for the view "+dView);

			for (Iterator<String> iterator2 = dFuncs.iterator(); iterator2
					.hasNext();) {
				String sFunc = iterator2.next();

				// build the function
				Map<String, String> fProps = database.getStorage()
						.getProperties(sFunc,
								EntityModelVocabulary.FUNCTION.name());
				Function f = FunctionRepository.buildFunction(fProps.get("name"),
						fProps.get("data"));
				v.addFunction(f);
				
				if(isProject){
					v.setIdentifier(project.getIdentifier()+v.getIdentifier());
				}
				
			}
		} else {
			System.out.println("Fail to create the view: " + dView);
		}
		return v;
	}

	public Boolean updateDatabase(View v, Project p) {

		updateDatabase(v);
		return database.getStorage().relationship(
				EntityModelVocabulary.PROJECT.name(), p.getIdentifier(),
				EntityModelVocabulary.VIEW.name(), v.getIdentifier(),
				RelationshipModelVocabulary.HAS_VIEW.name(), 0);

	}

	@SuppressWarnings("rawtypes")
	/**
	 * Save view and associated functions in database
	 * The edge of the relation has the position of the function as property to preserve the order
	 * @param v
	 */
	public Boolean updateDatabase(View v) {

		// create the new view in database
		if (database.getStorage().entity(EntityModelVocabulary.VIEW.name(),
				v.getIdentifier())) {

			Pair[] props = { Pair.of("metadata", v.getMetadata().getValue()) };
			database.getStorage().properties(EntityModelVocabulary.VIEW.name(),
					v.getIdentifier(), props);

			int i = 0;
			for (Iterator iterator = v.getFunctions().iterator(); iterator
					.hasNext();) {
				Function f = (Function) iterator.next();

				// associate the related functions in database
				database.getStorage().entity(
						EntityModelVocabulary.FUNCTION.name(),
						f.getIdentifier());
				
				Pair[] propsFunction = { Pair.of("data", f.getData()),Pair.of("name", f.getName()) };
				database.getStorage().properties(EntityModelVocabulary.FUNCTION.name(),
						f.getIdentifier(), propsFunction);
				
				database.getStorage().relationship(
						EntityModelVocabulary.VIEW.name(), v.getIdentifier(),
						EntityModelVocabulary.FUNCTION.name(),
						f.getIdentifier(),
						RelationshipModelVocabulary.HAS_FUNCTION.name(), i);
				i++;
			}

			return true;
		} else {
			return false;
		}

	}

	public void addCustomView(Project project, ViewRequest request) {
		Function f = FunctionRepository.buildFunction(request.getFunction(),
				request.getData());
		if (f != null) {
			f.setData(request.getData());
			Metadata m = project.getMetadataRepository().getMetadataFromName(
					request.getMetadata());
			if (m != null) {
				View v = new View(m);
				v.addFunction(f);
				v.setIdentifier(project.getIdentifier() + v.getIdentifier());

				if (updateDatabase(v)) {
					database.getStorage()
							.relationship(
									EntityModelVocabulary.PROJECT.name(),
									project.getIdentifier(),
									EntityModelVocabulary.VIEW.name(),
									v.getIdentifier(),
									RelationshipModelVocabulary.HAS_ENABLED_VIEW
											.name(), 0);
				} else {
					database.getStorage()
							.replaceRelationship(
									EntityModelVocabulary.PROJECT.name(),
									project.getIdentifier(),
									EntityModelVocabulary.VIEW.name(),
									v.getIdentifier(),
									RelationshipModelVocabulary.HAS_DISABLED_VIEW
											.name(),
									RelationshipModelVocabulary.HAS_ENABLED_VIEW
											.name(), 0);
				}

			} else {
				System.out.println("The metadata do not exist !");
			}

		} else {
			System.out.println("The function do not exist !");
		}
	}

	public void disableCustomView(Project p, ViewDisableRequest request) {

		database.getStorage().replaceRelationship(
				EntityModelVocabulary.PROJECT.name(), p.getIdentifier(),
				EntityModelVocabulary.VIEW.name(), request.getIdentifier(),
				RelationshipModelVocabulary.HAS_ENABLED_VIEW.name(),
				RelationshipModelVocabulary.HAS_DISABLED_VIEW.name(), 0);
	}

	public void addFunction(Project p, FunctionRequest request) {

		View temp = buildView(request.getView(), p);
		Function f = FunctionRepository.buildFunction(request.getFunction(),request.getData());
		Integer i = temp.getFunctions().size();

		// associate the related functions in database
		database.getStorage().entity(EntityModelVocabulary.FUNCTION.name(),
				f.getIdentifier());
		
		@SuppressWarnings("rawtypes")
		Pair[] propsFunction = { Pair.of("data", f.getData()),Pair.of("name", f.getName()) };
		database.getStorage().properties(EntityModelVocabulary.FUNCTION.name(),
				f.getIdentifier(), propsFunction);
		
		database.getStorage().relationship(EntityModelVocabulary.VIEW.name(),
				temp.getIdentifier(), EntityModelVocabulary.FUNCTION.name(),
				f.getIdentifier(),
				RelationshipModelVocabulary.HAS_FUNCTION.name(), i);

	}

	public List<View> getProjectSystemViews(Project p) {

		List<View> views = new ArrayList<View>();
		Set<String> viewsIds = database.getStorage().getChilds(
				EntityModelVocabulary.PROJECT.name(), p.getIdentifier(),
				RelationshipModelVocabulary.HAS_VIEW.name());

		for (Iterator<String> iterator = viewsIds.iterator(); iterator
				.hasNext();) {
			String vId = iterator.next();
			View v = buildView(vId, p);
			views.add(v);
		}

		return views;
	}

	public List<View> getProjectCustomViews(Project p) {

		List<View> views = new ArrayList<View>();
		Set<String> viewsIds = database.getStorage().getChilds(
				EntityModelVocabulary.PROJECT.name(), p.getIdentifier(),
				RelationshipModelVocabulary.HAS_ENABLED_VIEW.name());

		for (Iterator<String> iterator = viewsIds.iterator(); iterator
				.hasNext();) {
			String vId = iterator.next();
			View v = buildView(vId, p);
			views.add(v);
		}

		return views;
	}

	public Database getDatabase() {
		return database;
	}

	public void setDatabase(Database database) {
		this.database = database;
	}
}
