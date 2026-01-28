package com.senolys.com3t.functional;

import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.logging.Logger;

import org.apache.commons.lang3.tuple.Pair;

import com.senolys.com3t.input.view.View;
import com.senolys.com3t.migration.model.Mapping;
import com.senolys.com3t.migration.model.ModelCase;
import com.senolys.com3t.migration.model.ModelCaseType;
import com.senolys.com3t.migration.model.Project;
import com.senolys.com3t.migration.model.condition.Condition;
import com.senolys.com3t.migration.model.v4.EntityModelVocabulary;
import com.senolys.com3t.migration.model.v4.RelationshipModelVocabulary;
import com.senolys.com3t.migration.service.Database;

public class CaseManagement {

	@SuppressWarnings("unused")
	private static final Logger logger = Logger.getLogger(CaseManagement.class
			.getName());

	private final Database database;

	public CaseManagement(Database d) {
		super();
		this.database = d;
	}

	@SuppressWarnings("rawtypes")
	public ModelCase addCaseToDatabase(String reference, ModelCaseType type, String parent) {

		ModelCase mcase = new ModelCase(type);
		mcase.setIdentifier(reference);
		Pair[] props = { Pair.of("type", type.name()) };

		database.getStorage().entity(EntityModelVocabulary.CASE.name(), mcase.getIdentifier());

		if (parent != null) {
			database.getStorage()
					.relationship(
							EntityModelVocabulary.CASE.name(),
							parent,
							EntityModelVocabulary.CASE.name(),
							mcase.getIdentifier(),
							RelationshipModelVocabulary.HAS_CHILD
									.name(),
							0);
		}

		database.getStorage().properties(EntityModelVocabulary.CASE.name(),
				mcase.getIdentifier(), props);
		return mcase;
	}

	/**
	 * save the conditions and mapping of a case in database
	 * 
	 * @param mc
	 */
	public void updateDatabase(ModelCase mc) {

		// add condition
		for (Iterator<Condition> iterator = mc.getConditions().iterator(); iterator
				.hasNext();) {
			Condition c = iterator.next();
			this.addConditionToCase(c, mc.getIdentifier());
		}

		// add mappings
		for (Iterator<Mapping> iterator = mc.getMappings().iterator(); iterator
				.hasNext();) {
			Mapping m = iterator.next();
			this.addMappingToCase(m, mc.getIdentifier());
		}

	}

	@SuppressWarnings("rawtypes")
	public void addMappingToCase(Mapping m, String idCase) {

		// the mapping entity
		database.getStorage().entity(EntityModelVocabulary.MAPPING.name(),
				m.getIdentifier());

		// the mapping concerns an object

		if (m.getObject() != null) {

			Pair[] props = {
					Pair.of("object", m.getObject().getIdentifier()),
					Pair.of("target", m.getObject().getTarget()),
					Pair.of("reference", m.getReference()),
					Pair.of("isDomainIdentifier", m.getObject().getIsDomainIdentifier().toString()),
					Pair.of("domainIdentifier",
							m.getObject().getDomainIdentifier() == null ? "" : m.getObject().getDomainIdentifier()),
					Pair.of("objectDependsOnView", m.getObject().getObjectDependsOnView().toString())
			};

			database.getStorage().properties(EntityModelVocabulary.MAPPING.name(),
					m.getIdentifier(), props);

			// the mapping is child of a case
			database.getStorage().relationship(EntityModelVocabulary.CASE.name(),
					idCase, EntityModelVocabulary.MAPPING.name(),
					m.getIdentifier(),
					RelationshipModelVocabulary.HAS_MAPPING.name(), 0);

			// the mapping is linked to a view
			database.getStorage().relationship(
					EntityModelVocabulary.MAPPING.name(), m.getIdentifier(),
					EntityModelVocabulary.VIEW.name(), m.getView().getIdentifier(),
					RelationshipModelVocabulary.HAS_VIEW.name(), 0);

			if (m.getObject().getViewSource() != null) {
				database.getStorage().relationship(
						EntityModelVocabulary.MAPPING.name(), m.getIdentifier(),
						EntityModelVocabulary.VIEW.name(), m.getObject().getViewSource().getIdentifier(),
						RelationshipModelVocabulary.HAS_VIEW_SOURCE.name(), 0);
			}

		} else {
			System.out.println("Mapping's object " + m.getIdentifier()
					+ " is NULL, check if the object is correctly managed in dedicated repositories !");
		}

	}

	@SuppressWarnings("rawtypes")
	public void addConditionToCase(Condition c, String idCase) {

		// create the condition

		database.getStorage().entity(EntityModelVocabulary.CONDITION.name(),
				c.getIdentifier());

		Pair[] props = { Pair.of("group", c.getGroup()) };
		database.getStorage().properties(EntityModelVocabulary.CONDITION.name(),
				c.getIdentifier(), props);

		// link to operator
		database.getStorage().entity(EntityModelVocabulary.OPERATOR.name(),
				c.getOperator().getIdentifier());
		database.getStorage().relationship(
				EntityModelVocabulary.CONDITION.name(), c.getIdentifier(),
				EntityModelVocabulary.OPERATOR.name(),
				c.getOperator().getIdentifier(),
				RelationshipModelVocabulary.HAS_OPERATOR.name(), 0);

		// link to test
		database.getStorage().entity(EntityModelVocabulary.TEST.name(),
				c.getTest().getIdentifier());
		database.getStorage().relationship(
				EntityModelVocabulary.CONDITION.name(), c.getIdentifier(),
				EntityModelVocabulary.TEST.name(), c.getTest().getIdentifier(),
				RelationshipModelVocabulary.HAS_TEST.name(), 0);

		// link to view
		database.getStorage().relationship(
				EntityModelVocabulary.CONDITION.name(), c.getIdentifier(),
				EntityModelVocabulary.VIEW.name(), c.getView().getIdentifier(),
				RelationshipModelVocabulary.HAS_VIEW.name(), 0);

		// link to parent case
		database.getStorage().relationship(EntityModelVocabulary.CASE.name(),
				idCase, EntityModelVocabulary.CONDITION.name(),
				c.getIdentifier(),
				RelationshipModelVocabulary.HAS_CONDITION.name(), 0);
	}

	/**
	 * Browse all the cases for linking the mappings to the project according to
	 * related conditions. Note that at this time we do not care about
	 * inheritance of cases. This feature is only used for the rule engine at
	 * migration time.
	 * 
	 * @param conditions
	 * @param projectIdentifier
	 */
	public void browseCasesForActivation(List<View> views, Project project) {

		// browse the cases (starting by root)
		Set<String> level = new HashSet<String>();
		Set<String> temp = new HashSet<String>();
		level = database.getStorage().getChilds(
				EntityModelVocabulary.CASE.name(), "root",
				RelationshipModelVocabulary.HAS_CHILD.name());

		if (level.size() > 0) {
			do {
				for (Iterator<String> iterator = level.iterator(); iterator
						.hasNext();) {
					String child = iterator.next();

					linkMappingsToProject(child, views, project);
					temp.addAll(database.getStorage().getChilds(
							EntityModelVocabulary.CASE.name(), child,
							RelationshipModelVocabulary.HAS_CHILD.name()));
				}

				level.clear();
				for (Iterator<String> iterator = temp.iterator(); iterator
						.hasNext();) {
					String sc = iterator.next();
					level.add(sc);
				}
				temp.clear();
			} while (level.size() > 0);
		} else {
			System.out.println("No childs from root !");
		}

	}

	public void linkMappingsToProject(String c, List<View> views,
			Project p) {
		Set<String> conds = database.getStorage().getChilds(
				EntityModelVocabulary.CASE.name(), c,
				RelationshipModelVocabulary.HAS_CONDITION.name());
		for (Iterator<String> iterator = conds.iterator(); iterator.hasNext();) {
			String cond = iterator.next();

			Set<String> cViews = database.getStorage().getChilds(
					EntityModelVocabulary.CONDITION.name(), cond,
					RelationshipModelVocabulary.HAS_VIEW.name());

			Boolean link = false; // to test if a project's view is related to current condition
			for (Iterator<View> iterator2 = views.iterator(); iterator2.hasNext();) {
				View v = iterator2.next();
				if (cViews.contains(v.getIdentifier())) {
					link = true;
					break;
				}
			}

			// if condition from database match with project conditions
			if (link) {
				Set<String> mappings = database.getStorage().getChilds(
						EntityModelVocabulary.CASE.name(), c,
						RelationshipModelVocabulary.HAS_MAPPING.name());

				// each mapping of the case is linked to the project
				for (Iterator<String> iterator2 = mappings.iterator(); iterator2
						.hasNext();) {
					String map = iterator2.next();

					database.getStorage().relationship(
							EntityModelVocabulary.PROJECT.name(),
							p.getIdentifier(),
							EntityModelVocabulary.MAPPING.name(),
							map,
							RelationshipModelVocabulary.HAS_ENABLED_MAPPING
									.name(),
							0);

					// we also check for the views of the (already in database) mapping to detect if
					// project's generated views are already mapped or not
					Set<String> mViews = database.getStorage().getChilds(
							EntityModelVocabulary.MAPPING.name(), map,
							RelationshipModelVocabulary.HAS_VIEW.name());
					for (Iterator<String> iterator3 = mViews.iterator(); iterator3
							.hasNext();) {
						String v = iterator3.next();
						Map<String, String> data = database.getStorage().getProperties(v,
								EntityModelVocabulary.VIEW.name());
						if (data.containsKey("metadata")) {
							p.addMappedView(data.get("metadata"));
						}
					}

				}
				break;
			} else {
				// logger.info("Conditions of " + c + " are not related to project views");
			}
		}

	}

}
