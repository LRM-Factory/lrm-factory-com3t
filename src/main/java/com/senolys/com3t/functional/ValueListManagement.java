package com.senolys.com3t.functional;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.apache.commons.lang3.tuple.Pair;
import org.springframework.ui.Model;

import com.senolys.com3t.io.ValueListRequest;
import com.senolys.com3t.io.ValueRequest;
import com.senolys.com3t.migration.model.Project;
import com.senolys.com3t.migration.model.v4.EntityModelVocabulary;
import com.senolys.com3t.migration.model.v4.RelationshipModelVocabulary;
import com.senolys.com3t.migration.model.vlist.ValueList;
import com.senolys.com3t.migration.service.Database;

public class ValueListManagement {

	private Database database;

	public ValueListManagement(Database d) {
		super();
		this.database = d;
	}

	/**
	 * Prepare the spring model for thymeleaf
	 * @param model
	 * @param project
	 * @param vlist
	 * @param isProject
	 */
	public void prepareModel(Model model, Project project, String vlist,
			Boolean isProject) {

		List<ValueList> systemValueLists = this.getListsOfValues(
				EntityModelVocabulary.SYSTEM, "system");
		List<ValueList> projectValueLists = this.getListsOfValues(
				EntityModelVocabulary.PROJECT, project.getIdentifier());
		model.addAttribute("systemValueLists", systemValueLists);
		model.addAttribute("projectValueLists", projectValueLists);
		model.addAttribute("valueListRequest", new ValueListRequest());
		model.addAttribute("valueRequest", new ValueRequest());
		model.addAttribute("valueListDisableRequest", new ValueListRequest());
		model.addAttribute("valueDisableRequest", new ValueRequest());

		// the user request for a specific value list
		ValueList vl = null;
		Boolean isSystem = false;
		if (vlist != null) {
			if (isProject) {
				for (Iterator<ValueList> iterator = projectValueLists
						.iterator(); iterator.hasNext();) {
					ValueList tvl = iterator.next();
					if (tvl.getName().equals(vlist)) {
						vl = tvl;
						break;
					}
				}
			} else {
				for (Iterator<ValueList> iterator = systemValueLists.iterator(); iterator
						.hasNext();) {
					ValueList tvl = iterator.next();
					if (tvl.getName().equals(vlist)) {
						vl = tvl;
						isSystem = true;
						break;
					}
				}
			}
		}
		model.addAttribute("vlist", vl);
		model.addAttribute("isSystem", isSystem);

	}

	/**
	 * Get lists of values from a project or the system
	 * 
	 * @param p
	 *            the project
	 * @param type
	 *            Can be PROJECT or SYSTEM
	 */
	public List<ValueList> getListsOfValues(EntityModelVocabulary type,
			String identifier) {

		List<ValueList> vLists = new ArrayList<ValueList>();

		Set<String> lists = database.getStorage().getChilds(type.name(),
				identifier,
				RelationshipModelVocabulary.HAS_ENABLED_VALUELIST.name());

		for (Iterator<String> iterator = lists.iterator(); iterator.hasNext();) {
			String list = iterator.next();

			Map<String, String> vListProps = database
					.getStorage()
					.getProperties(list, EntityModelVocabulary.VALUELIST.name());

			ValueList vlist = new ValueList(vListProps.get("name"));

			Set<String> values = database.getStorage().getChilds(
					EntityModelVocabulary.VALUELIST.name(), list,
					RelationshipModelVocabulary.HAS_ENABLED_VALUE.name());

			for (Iterator<String> iterator2 = values.iterator(); iterator2
					.hasNext();) {
				String value = iterator2.next();

				Map<String, String> vProps = database.getStorage()
						.getProperties(value,
								EntityModelVocabulary.VALUE.name());

				if (vlist.getValues().get(vProps.get("key")) == null) {
					vlist.getValues().put(vProps.get("key"),
							new ArrayList<String>());
				}
				vlist.getValues().get(vProps.get("key"))
						.add(vProps.get("value"));

			}

			vLists.add(vlist);
		}

		return vLists;
	}

	/**
	 * Create a custom list of values for a project
	 * 
	 * @param p
	 * @param request
	 */
	public void createValueListFromExternalRequest(Project p,
			ValueListRequest request) {

		String name = clean(request.getName());
		String identifier = p.getIdentifier() + name;

		if (database.getStorage().entity(
				EntityModelVocabulary.VALUELIST.name(), identifier)) {

			@SuppressWarnings("rawtypes")
			Pair[] props = { Pair.of("name", name) };
			database.getStorage().properties(
					EntityModelVocabulary.VALUELIST.name(), identifier, props);

			database.getStorage()
					.relationship(
							EntityModelVocabulary.PROJECT.name(),
							p.getIdentifier(),
							EntityModelVocabulary.VALUELIST.name(),
							identifier,
							RelationshipModelVocabulary.HAS_ENABLED_VALUELIST
									.name(), 0);

		} else {
			// enable the list of values with project (taking into account
			// potential
			// existing relationship)
			database.getStorage()
					.replaceRelationship(
							EntityModelVocabulary.PROJECT.name(),
							p.getIdentifier(),
							EntityModelVocabulary.VALUELIST.name(),
							identifier,
							RelationshipModelVocabulary.HAS_DISABLED_VALUELIST
									.name(),
							RelationshipModelVocabulary.HAS_ENABLED_VALUELIST
									.name(), 0);
		}

	}

	/**
	 * Method to link a single value to a value-list
	 * 
	 * @param request
	 */
	public void createValueFromExternalRequest(Project p, ValueRequest request) {

		String vId = clean(request.getKey() + request.getValue());
		String vListId = p.getIdentifier() + request.getList();

		if (database.getStorage().entity(EntityModelVocabulary.VALUE.name(),
				vId)) {
			@SuppressWarnings("rawtypes")
			Pair[] props = { Pair.of("key", request.getKey()),
					Pair.of("value", request.getValue()) };
			database.getStorage().properties(
					EntityModelVocabulary.VALUE.name(), vId, props);

			database.getStorage().relationship(
					EntityModelVocabulary.VALUELIST.name(), vListId,
					EntityModelVocabulary.VALUE.name(), vId,
					RelationshipModelVocabulary.HAS_ENABLED_VALUE.name(), 0);
		} else {

			// enable the value with list (taking into account potential
			// existing relationship)
			database.getStorage().replaceRelationship(
					EntityModelVocabulary.VALUELIST.name(), vListId,
					EntityModelVocabulary.VALUE.name(), vId,
					RelationshipModelVocabulary.HAS_DISABLED_VALUE.name(),
					RelationshipModelVocabulary.HAS_ENABLED_VALUE.name(), 0);
		}
	}

	public void disableValueListFromExternalRequest(Project p,
			ValueListRequest request) {
		String vListId = p.getIdentifier() + request.getName();

		database.getStorage().replaceRelationship(
				EntityModelVocabulary.PROJECT.name(), p.getIdentifier(),
				EntityModelVocabulary.VALUELIST.name(), vListId,
				RelationshipModelVocabulary.HAS_ENABLED_VALUELIST.name(),
				RelationshipModelVocabulary.HAS_DISABLED_VALUELIST.name(), 0);
	}

	public void disableValueFromExternalRequest(Project p, ValueRequest request) {

		String vId = clean(request.getKey() + request.getValue());
		String vListId = p.getIdentifier() + request.getList();

		database.getStorage().replaceRelationship(
				EntityModelVocabulary.VALUELIST.name(), vListId,
				EntityModelVocabulary.VALUE.name(), vId,
				RelationshipModelVocabulary.HAS_ENABLED_VALUE.name(),
				RelationshipModelVocabulary.HAS_DISABLED_VALUE.name(), 0);
	}

	// #################################
	// System part

	public void createSystemValueList(String name) {
		database.getStorage().entity(EntityModelVocabulary.VALUELIST.name(),
				name);

		@SuppressWarnings({ "rawtypes"})
		Pair[] props = { Pair.of("name", name) };
		database.getStorage().properties(
				EntityModelVocabulary.VALUELIST.name(), name, props);

		database.getStorage().relationship(EntityModelVocabulary.SYSTEM.name(),
				"system", EntityModelVocabulary.VALUELIST.name(), name,
				RelationshipModelVocabulary.HAS_ENABLED_VALUELIST.name(), 0);
	}

	public void createSystemValue(String list, String key, String value) {

		String vId = clean(key + value);

		database.getStorage().entity(EntityModelVocabulary.VALUE.name(), vId);

		@SuppressWarnings("rawtypes")
		Pair[] props = { Pair.of("key", key), Pair.of("value", value) };
		database.getStorage().properties(EntityModelVocabulary.VALUE.name(),
				vId, props);

		database.getStorage().relationship(
				EntityModelVocabulary.VALUELIST.name(), list,
				EntityModelVocabulary.VALUE.name(), vId,
				RelationshipModelVocabulary.HAS_ENABLED_VALUE.name(), 0);

	}

	public String clean(String dirty) {
		if (dirty != null) {
			char[] charfield = dirty.toCharArray();
			String clean = "";
			for (int i = 0; i < charfield.length; i++) {
				if (Character.isLetter(charfield[i])) {
                    clean += charfield[i];
                }else if(Character.isDigit(charfield[i])){
                    clean += charfield[i];
                }
			}
			return clean;
		} else
			return null;
	}

	public Database getDatabase() {
		return database;
	}

	public void setDatabase(Database database) {
		this.database = database;
	}

}
