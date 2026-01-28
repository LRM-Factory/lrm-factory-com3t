package com.senolys.com3t.service;

import co.elastic.clients.elasticsearch._types.FieldSort;
import co.elastic.clients.elasticsearch._types.SortOptions;
import co.elastic.clients.elasticsearch._types.SortOrder;
import co.elastic.clients.elasticsearch._types.query_dsl.*;
import co.elastic.clients.elasticsearch._types.query_dsl.Query;
import com.senolys.com3t.migration.Migration;
import com.senolys.com3t.migration.model.Project;
import com.senolys.com3t.migration.model.out.MigrationAttribute;
import com.senolys.com3t.migration.model.out.MigrationEntity;
import com.senolys.com3t.migration.model.out.MigrationRelationship;
import com.senolys.com3t.migration.model.out.OntologyVocabulary;
import com.senolys.com3t.model.dto.Outcoming;
import com.senolys.com3t.storage.elastic.ElasticEntity;
import com.senolys.com3t.storage.elastic.ElasticRecord;
import com.senolys.com3t.storage.elastic.Property;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.elasticsearch.BulkFailureException;
import org.springframework.data.elasticsearch.client.elc.NativeQuery;
import org.springframework.data.elasticsearch.client.elc.NativeQueryBuilder;
import org.springframework.data.elasticsearch.core.*;
import org.springframework.data.elasticsearch.core.mapping.IndexCoordinates;
import org.springframework.data.elasticsearch.core.query.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

@Service
@Transactional
public class EntityStorageService {

	@Value("${com3t.elastic.chunk.size}")
	private int PAGE_SIZE;
	private static final String ELASTIC_ENTITY_INDEX = "elasticentityindex";
	private static final int DEFAULT_PAGE_SIZE = 50;

	private static final Duration PIT_DURATION = Duration.ofHours(1);

	@Autowired
	private ElasticsearchOperations searchOperations;

//	@Autowired
//	private ElasticEntityRepository repository;

	private final Logger logger = LoggerFactory.getLogger(EntityStorageService.class);

	/**
	 * Save an elastic entity internal POJO into database
	 *
	 * @param entity
	 * @return
	 */
	public String createElasticRecordIndex(ElasticEntity entity) {
		logger.info("[COMET] - info: Indexing an entity...");
		IndexQuery indexQuery = new IndexQueryBuilder().withId(entity.getId())
				.withObject(entity).build();
		return searchOperations.index(indexQuery, IndexCoordinates.of(ELASTIC_ENTITY_INDEX));
	}

	public List<ElasticEntity> findAll() {
		logger.info("[COMET] - info: Find all entities...");
		List<ElasticEntity> results = new ArrayList<ElasticEntity>();
		NativeQuery builtQuery = NativeQuery.builder()
				.withQuery(QueryBuilders.matchAll().build()._toQuery()).withPageable(PageRequest.of(0, 500)).build();
		SearchHits<ElasticEntity> searchForRecords = searchOperations.search(builtQuery, ElasticEntity.class,
				IndexCoordinates.of(ELASTIC_ENTITY_INDEX));

		searchForRecords.forEach(searchHit -> {
			ElasticEntity elasticEntity = searchHit.getContent();
			results.add(elasticEntity);

		});

		return results;
	}

	public Long countEntities() {
		logger.info("[COMET] - info: Count all entities...");
		NativeQuery builtQuery = NativeQuery.builder()
				.withQuery(QueryBuilders.matchAll().build()._toQuery()).build();
		return searchOperations.count(builtQuery, ElasticEntity.class,
				IndexCoordinates.of(ELASTIC_ENTITY_INDEX));
	}

	private ElasticEntity findFirstEntityByOneAttribute(String attributeName, String value) {
		logger.info("[COMET] - info: Finding first entity match attribute...");
		List<ElasticEntity> results = new ArrayList<ElasticEntity>();
		Query query = MatchQuery.of(m -> m.field(attributeName).query(value))._toQuery();
		NativeQuery builtQuery = NativeQuery.builder()
				.withSourceFilter(new FetchSourceFilterBuilder().withIncludes().build()).withQuery(query)
				.withPageable(PageRequest.of(0, 20)).build();
		SearchHits<ElasticEntity> searchForRecords = searchOperations.search(builtQuery, ElasticEntity.class,
				IndexCoordinates.of(ELASTIC_ENTITY_INDEX));

		searchForRecords.forEach(searchHit -> {

			ElasticEntity elasticEntity = searchHit.getContent();
			results.add(elasticEntity);
		});

		if (results.size() > 0) {
			return results.get(0);
		} else {
			return null;
		}
	}

	public ElasticEntity findByIdentifier(String identifier) {
		return findFirstEntityByOneAttribute("identifier", identifier);
	}

	/**
	 * @param projectIdentifier
	 * @param migrationEntities
	 * @param equivalences
	 * @param outcoming
	 * @return
	 */
	private EntityTransformationDTO createElasticEntitiesFromMigrationEntities(
			String projectIdentifier,
			List<MigrationEntity> migrationEntities,
			Map<String, String> equivalences,
			Outcoming outcoming
	) {
		EntityTransformationDTO transformation = new EntityTransformationDTO();

		Map<String, ElasticEntity> createdEntities = new HashMap<String, ElasticEntity>(); // Save entity information in memory
		Map<String, String> uriEquivalences = new HashMap<String, String>();
		Map<String, Integer> entityFrequencies = new HashMap<>();

		for (MigrationEntity migrationEntity : migrationEntities) {
			boolean newEntity = false;
			String identifier = migrationEntity.getIdentifier();
			String uri = migrationEntity.getUri();

			// Save new identifiers if domainIdentifier was fixed in outcoming
			if(migrationEntity.getDomainIdentifier() != null && migrationEntity.getDomainIdentifier().startsWith("http")) {
				uriEquivalences.put(identifier,  migrationEntity.getDomainIdentifier());
			}

			ElasticEntity entity = createdEntities.get(identifier);
			if (entity != null) {
				// Entity is found in RAM
				entity.addProject(projectIdentifier);
			} else {
				if (equivalences.containsKey(identifier)) {
					entity = createdEntities.get(equivalences.get(identifier));
					if (entity == null) { // Equivalent entity is not found -> create a new entity in RAM
						String suffix = equivalences.get(identifier);
						entity = new ElasticEntity(projectIdentifier, suffix, migrationEntity.getType());

						entity.setUri(uri);
						newEntity = true;
						createdEntities.put(suffix, entity);
					}
				} else {
					// No entity in RAM nor in equivalences -> create a new entity in RAM
					entity = new ElasticEntity(projectIdentifier, identifier, migrationEntity.getType());

					entity.setUri(uri);
					newEntity = true;
					createdEntities.put(identifier, entity);
				}
			}

			// For only newly created entities in RAM
			if (newEntity) entity.copyAttributesFrom(migrationEntity, outcoming);

			// count entities per type (init count or increment)
			entityFrequencies.compute(migrationEntity.getType(), (key, value) -> (value == null) ? 1 : value + 1);
		}

		transformation.setCreatedEntities(createdEntities);
		transformation.setUriEquivalences(uriEquivalences);

		return transformation;
	}

	public void saveAllDeduplicatedEntities(String projectId, List<MigrationEntity> migrationEntities, Map<String, String> equivalences, Outcoming outcoming) {
		EntityTransformationDTO transformation =
				createElasticEntitiesFromMigrationEntities(projectId, migrationEntities, equivalences, outcoming);

		logger.info("[COM3T] - info || before normalization loop");
		// second round for managing the relationships
		migrationEntities.forEach(me -> normalizeRelationships(me, equivalences, transformation.getCreatedEntities(), transformation.getUriEquivalences()));
		logger.info("[COM3T] - info || after normalization loop");

		logger.info("Saving entities...");
		long initialCount = countEntities();
		logger.info(" --- Entities already indexed in database : " + initialCount);
		List<ElasticEntity> allEntities = transformation.getCreatedEntities().values().stream().toList();
		saveElasticEntities(allEntities);
		logger.info("---------- Finished indexing !");
	}


	private void showPercent(int i, int total, int currentPercent) {
		if (Math.floor(i * 100.0 / total) > currentPercent) {
			currentPercent = (int) Math.floor(i * 100.0 / total);
			logger.info("[COM3T] - Indexing progress is " + currentPercent + "%...");
		}
	}


	public void saveMigration(Migration migration, Outcoming outcoming) throws IOException, InterruptedException {

		logger.info("[COMET] - info: Saving migration...");
		Map<String, ElasticEntity> entities = new HashMap<String, ElasticEntity>(); // Save entity information in memory

		logger.info("[COM3T] - info || count data: " + migration.getData().size());
		logger.info("[COM3T] - info || count equivalences: " + migration.getEquivalences().size());
		logger.info("[COM3T] - info || count entity freq: " + migration.getEntityFrequency().size());
		logger.info("[COM3T] - info || count stats: " + migration.getProject().getStatistics().size());
		logger.info("[COM3T] - info || count mapped views: " + migration.getProject().getMappedViews().size());
		logger.info("[COM3T] - info || count stats: " + migration.getProject().getStatistics().size());
		logger.info("[COM3T] - info || count records size: " + migration.getProject().getCatalog().getBuffers().get(0).getRecords().size());
		logger.info("[COM3T] - info || before main loop");

		for (MigrationEntity migrationEntity : migration.getData()) {

			boolean found = false;
			final String identifier = migrationEntity.getIdentifier();
			final String uri = migrationEntity.getUri();

			ElasticEntity entity = entities.get(identifier); // Search for entity in RAM
			if (entity == null) {
				if (migration.getEquivalences().containsKey(identifier)) { // Entity has equivalence
					entity = entities.get(migration.getEquivalences().get(identifier));

					if (entity == null) { // Equivalent entity is not found -> create a new entity in RAM
						final String suffix = migration.getEquivalences().get(identifier);
						entity = new ElasticEntity(migration.getProject().getIdentifier(), suffix, migrationEntity.getType());
						entity.setUri(uri);
						entities.put(suffix, entity);
					} else {
						// Equivalent entity is found
						found = true;
					}

				} else {

					// No entity in RAM nor in equivalences -> create a new entity in RAM
					entity = new ElasticEntity(migration.getProject().getIdentifier(), identifier, migrationEntity.getType());
					entity.setUri(uri);
					entities.put(identifier, entity);
				}
			} else {
				// Entity is found in RAM
				entity.getProjects().add(new Property(Project.URI, migration.getProject().getIdentifier()));
				found = true;
			}

			// For only newly created entities in RAM
			if (!found && entity != null) {
				//For every attribute of the migration entity, add it as property to the entity
				//Special case when the attribute is a title
				for (final MigrationAttribute attribute : migrationEntity.getAttributes()) {
					if (!attribute.getUri().startsWith(outcoming.COM3T) && attribute.getData() != null) {
						entity.addAttribute(new Property(attribute.getUri(), attribute.getData()));
						if (attribute.getUri().equals(
								outcoming.attribute(OntologyVocabulary.titleOfTheWork.name()).getUri())) {
							entity.setTitle(attribute.getData());
							// System.out.println("Save entity description : "+ma.getData());
						}
					}
				}
			}

			if (!migration.getEntityFrequency().containsKey(migrationEntity.getType())) {
				migration.getEntityFrequency().put(migrationEntity.getType(), 0);
			}
			migration.getEntityFrequency().put(migrationEntity.getType(),
					migration.getEntityFrequency().get(migrationEntity.getType()) + 1);

		}

		logger.info("[COM3T] - info || after main loop");
		logger.info("[COM3T] - info || before normalization loop");
		// second round for managing the relationships
		migration.getData().forEach(me -> normalizeRelationships(me, migration, entities));
		logger.info("[COM3T] - info || after normalization loop");

		logger.info("Saving entities...");

		// Case of automated FRBRisation (all MARC files are first FRBRisation)
		// Then the export-frbrisation should be called
		if (migration.getProject().getSave()) {

			long initialCount = countEntities();
			logger.info(" --- Entities already indexed in database : " + initialCount);

			// Save step using a buffer
			final List<ElasticEntity> buffer = new ArrayList<>();
			int progressPercent = 0;
			int total = entities.values().size();
			List<ElasticEntity> allEntities = entities.values().stream().toList();
			for (int i = 0; i < total; i++) {
				buffer.add(allEntities.get(i));
				if (i % 10000 == 0) {
					createElasticEntitiesIndex(buffer);
					buffer.clear();
					showPercent(i, total, progressPercent);
				}
			}
			createElasticEntitiesIndex(buffer);
			logger.info("[COM3T] - Indexing progress is 100%...");
			logger.info("---------- Finished indexing !");

		}
	}

	@Deprecated
	public void normalizeRelationships(final MigrationEntity MigrationEntity, Migration migration,
									   Map<String, ElasticEntity> entities) {

		final String identifier = MigrationEntity.getIdentifier();

		for (final MigrationRelationship mr : MigrationEntity.getRelationships()) {
			final String destIdentifier = mr.getDestIdentifier();
			final String destUri = mr.getUri();

			String idSource = "";
			String idTarget = "";

			//
			if (migration.getEquivalences().containsKey(identifier)) {
				idSource = migration.getEquivalences().get(identifier);
			} else {
				idSource = identifier;
			}

			if (migration.getEquivalences().containsKey(destIdentifier)) {
				idTarget = migration.getEquivalences().get(destIdentifier);
			} else {
				idTarget = destIdentifier;
			}

			final ElasticEntity source = entities.get(idSource);
			final ElasticEntity target = entities.get(idTarget);

			if (source != null && target != null) {

				final String destFinalUri = target.getUri() + "#" + target.getIdentifier();
				source.getRelationships().add(new Property(destUri, destFinalUri));

			} else {
				// System.out.println("Impossible to create the relationship "+mr+" with source
				// "+idSource+":"+source+" and target
				// "+idTarget+":"+target);

			}
		}
	}

	/**
	 * Normalizer without Migration object
	 *
	 * @param migrationEntity
	 * @param equivalences
	 * @param entities
	 */
	public void normalizeRelationships(final MigrationEntity migrationEntity, Map<String, String> equivalences,
									   Map<String, ElasticEntity> entities, Map<String, String> uriEquivalences) {

		final String identifier = migrationEntity.getIdentifier();
		for (final MigrationRelationship mr : migrationEntity.getRelationships()) {
			final String destIdentifier = mr.getDestIdentifier();
			final String relationURI = mr.getUri();

			String idSource = "";
			String idTarget = "";

			//
			idSource = equivalences.getOrDefault(identifier, identifier);
			idTarget = equivalences.getOrDefault(destIdentifier, destIdentifier);

			final ElasticEntity source = entities.get(idSource);
			final ElasticEntity target = entities.get(idTarget);

			if (source != null && target != null) {
				// May be call multiple times on same entity (source or target) due to relationships
				String toURI = target.getUri() + "#" + target.getIdentifier();

				// Keep idref if already exists as identifier
				if (target.getIdentifier().contains("https://www.idref.fr/")) {
					toURI = target.getIdentifier();
				}

				// Change identifiers if domainIdentifier was fixed in outcoming
				if(uriEquivalences.containsKey(target.getIdentifier())){
					toURI = uriEquivalences.get(target.getIdentifier());
				}
				source.addRelationship(relationURI, toURI);
			}

			// TODO  Put conditions above if no side-effects
			// Change identifiers if domainIdentifier was fixed in outcoming
			if(uriEquivalences.containsKey(source.getIdentifier())){
				source.setIdentifier(uriEquivalences.get(source.getIdentifier()));
			}

			try {
				if(uriEquivalences.containsKey(target.getIdentifier())){
					target.setIdentifier(uriEquivalences.get(target.getIdentifier()));
				}
			} catch (Exception e) {
				logger.info("Error, a relationship mapping has target null for source entity "+source.getIdentifier());
			}

		}
	}

	/**
	 * Save all entities in db (to avoid request too big, it chunks the queries
	 *
	 * @param entities
	 * @return
	 */
	private List<IndexedObjectInformation> saveElasticEntities(@NotNull List<ElasticEntity> entities) {

		List<IndexedObjectInformation> indexedDocuments = new ArrayList<>();

		AtomicInteger counter = new AtomicInteger();
		Collection<List<IndexQuery>> chunkedQueries = entities.stream()
				.map(entity -> new IndexQueryBuilder()
						.withId(entity.getId())
						.withObject(entity).build())
				.collect(Collectors.groupingBy(it -> counter.getAndIncrement() / PAGE_SIZE))
				.values();

		int total = entities.size();
		int savedEntities = 0;
		int percent = 0;
		int currentPercent = percent;

		for (List<IndexQuery> queries : chunkedQueries) {
			try{
				List<IndexedObjectInformation> infos = searchOperations.bulkIndex(
						queries,
						BulkOptions.builder().withRefreshPolicy(RefreshPolicy.WAIT_UNTIL).build(),
						ElasticEntity.class);
				indexedDocuments.addAll(infos);
			}catch (BulkFailureException e){
				e.getFailedDocuments().forEach((k,v) -> {
					logger.info(k + "---" + v);
//					for (IndexQuery query : queries) {
//						ElasticEntity entity = (ElasticEntity) query.getObject();
//						System.out.println(entity);
//					}
				});
			}

			// log saving progress
			savedEntities += queries.size();
			percent = (int) Math.floor(savedEntities * 100.0 / total);
			if (percent > currentPercent) {
				currentPercent = percent;
				logger.info("[COM3T] - Indexing progress is " + currentPercent + "%...");
			}

		}
		return indexedDocuments;

	}

	private List<IndexedObjectInformation> createElasticEntitiesIndex(List<ElasticEntity> entities) {
		List<IndexQuery> queries = entities.stream().map(entity -> new IndexQueryBuilder()
						.withId(entity.getId()).withOpType(null).withObject(entity).build())
				.collect(Collectors.toList());

		List<IndexedObjectInformation> indexedDocuments = searchOperations.bulkIndex(
				queries,
				BulkOptions.builder().withRefreshPolicy(RefreshPolicy.WAIT_UNTIL).build(),
				IndexCoordinates.of(ELASTIC_ENTITY_INDEX));
		return indexedDocuments;
	}

	/**
	 * Remove all internal entities from database
	 */
	public void deleteAllEntitiesRecords() {
		logger.info("[COMET] - info: Deleting all entities...");
		try{
			searchOperations.delete(searchOperations.matchAllQuery(), ElasticEntity.class,
					IndexCoordinates.of(ELASTIC_ENTITY_INDEX));
		}catch (BulkFailureException e){
			try {
				Thread.sleep(10000);
			} catch (InterruptedException ex) {
				throw new RuntimeException(ex);
			}
			searchOperations.delete(searchOperations.matchAllQuery(), ElasticEntity.class,
					IndexCoordinates.of(ELASTIC_ENTITY_INDEX));
		}
//		repository.deleteAll();
	}

//	public List<ElasticEntity> findAllEntitiesByProject(String project) {
//		logger.info("[COMET] - Find entities for project...");
//		List<ElasticEntity> records = new ArrayList<>();
//
//		WildcardQuery q1;
//		if (project.contains("-")) {
//			q1 = WildcardQuery.of(t -> t.field("projects.value.verbatim").value(project));
//		} else {
//			q1 = WildcardQuery.of(t -> t.field("projects.value").value(project));
//		}
//		ConstantScoreQuery q2 = ConstantScoreQuery.of(c -> c.filter(Query.of(q -> q.wildcard(q1))));
//		NestedQuery c = NestedQuery.of(m -> m.path("projects").query(mm -> mm.constantScore(q2)));
//		Query query = Query.of(m -> m.nested(c));
//
//		NativeQuery builtQuery = NativeQuery.builder()
//				.withSourceFilter(new FetchSourceFilterBuilder().withIncludes().build()).withQuery(query)
//				.withPageable(PageRequest.of(0, 1000))
//				.withScrollTime(Duration.ofMinutes(5L))
//				.build();
//
//		SearchHitsIterator<ElasticEntity> stream = searchOperations
//				.searchForStream(builtQuery, ElasticEntity.class, IndexCoordinates.of(ELASTIC_ENTITY_INDEX));
//
//		while (stream.hasNext()) {
//			ElasticEntity elasticRecord = stream.next().getContent();
//			records.add(elasticRecord);
//		}
//		stream.close();
//		return records;
//	}

	/**
	 * Provide an iterator to go through every Elastic entity
	 * @param projectId
	 * @return
	 */
	public List<ElasticEntity> findAllByProject(String projectId){
		PitProjectIterator iterator = new PitProjectIterator(projectId);
		List<ElasticEntity> entities = new ArrayList<>();
		do{
			entities.addAll(iterator.next());
		} while(iterator.hasNext());
		return entities;
	}

	public PitProjectIterator iteratorByProject(String projectId){
		return new PitProjectIterator(projectId);
	}

	private SearchHits<ElasticEntity> getElasticEntitiesPIT(String projectId, String pit, List<Object> searchAfter) {
		if(pit == null){
			logger.info("Creating PIT");
			pit = searchOperations.openPointInTime(IndexCoordinates.of(ELASTIC_ENTITY_INDEX), PIT_DURATION);
			logger.info("PIT was created: "+pit);
		}

		WildcardQuery q1;
		if (projectId.contains("-")) {
			q1 = WildcardQuery.of(t -> t.field("projects.value.verbatim").value(projectId));
		} else {
			q1 = WildcardQuery.of(t -> t.field("projects.value").value(projectId));
		}
		ConstantScoreQuery q2 = ConstantScoreQuery.of(c -> c.filter(Query.of(q -> q.wildcard(q1))));
		NestedQuery c = NestedQuery.of(m -> m.path("projects").query(mm -> mm.constantScore(q2)));
		Query query = Query.of(m -> m.nested(c));

		NativeQueryBuilder queryBuilder = NativeQuery.builder()
				.withPageable(Pageable.ofSize(PAGE_SIZE))
				.withSort(SortOptions.of(n -> n.field(FieldSort.of(f->f.field("identifier.keyword").order(SortOrder.Asc)))))
				.withSourceFilter(new FetchSourceFilterBuilder().withIncludes().build()).withQuery(query)
				.withPointInTime(new org.springframework.data.elasticsearch.core.query.Query.PointInTime(pit, PIT_DURATION))
				.withTrackTotalHits(true);

		if(searchAfter!= null){
			queryBuilder.withSearchAfter(searchAfter);
		}

		SearchHits<ElasticEntity> ret;
		try{
			ret = searchOperations.search(queryBuilder.build(), ElasticEntity.class);
		}catch (Exception e){
			//retry
			ret = searchOperations.search(queryBuilder.build(), ElasticEntity.class);
		}
		return ret;

	}

	public void deleteElasticRecordsByProject(String projectId) {
		logger.info("[COMET] - info: Deleting project entities...");
		WildcardQuery q1 = WildcardQuery.of(t -> t.field("projects.value.verbatim").value(projectId));
		ConstantScoreQuery q2 = ConstantScoreQuery.of(c -> c.filter(Query.of(q -> q.wildcard(q1))));
		NestedQuery c = NestedQuery.of(m -> m.path("projects").query(mm -> mm.constantScore(q2)));
		Query query = Query.of(m -> m.nested(c));
		NativeQuery builtQuery = NativeQuery.builder()
				.withSourceFilter(new FetchSourceFilterBuilder().withIncludes().build()).withQuery(query).build();
		try{
			ByQueryResponse a;
			do{
				a = searchOperations.delete(builtQuery, ElasticRecord.class,
						IndexCoordinates.of(ELASTIC_ENTITY_INDEX));
			} while (a.getTimedOut());
		}catch (Exception e){
			try {
				Thread.sleep(10000);
			} catch (InterruptedException ex) {
				System.out.println("Fail to sleep");
			}
			searchOperations.delete(builtQuery, ElasticRecord.class,
					IndexCoordinates.of(ELASTIC_ENTITY_INDEX));
		}
	}
	
	/**
	 * Plain old technical java method to change the key of a map
	 * @param <K>
	 * @param <V>
	 * @param map
	 * @param oldKey
	 * @param newKey
	 */
	public static <K, V> void replaceKey(Map<K, V> map, K oldKey, K newKey) {
        // Check if the old key exists in the map
        if (map.containsKey(oldKey)) {
            // Get the value associated with the old key
            V value = map.get(oldKey);

            // Remove the old key-value pair
            map.remove(oldKey);

            // Insert the new key with the old value
            map.put(newKey, value);
        }
    }


	public class PitProjectIterator implements Iterator<List<ElasticEntity>>, AutoCloseable {

		private final String projectId;
		private String pit = null;
		private List<Object> lastSortValues = null;
		private boolean hasNext = true;
		private long count = 0;

		private final List<ElasticEntity> next = new ArrayList<>();

		public PitProjectIterator(String projectId) {
			this.projectId = projectId;
		}


		@Override
		public boolean hasNext() {
			if(!hasNext){
				close();
				return false;
			}
			return true;
		}
		@Override
		public void close() {
			if (pit != null) {
				searchOperations.closePointInTime(pit);
				pit = null;
				logger.info("PIT was closed");
			}
		}

		@Override
		public List<ElasticEntity> next() {
			logger.info("Iterate over EE (current count = "+count+")");
			//get hits based on research
			SearchHits<ElasticEntity> searchHits = getElasticEntitiesPIT(projectId, pit, lastSortValues);
			//update total
			count+=searchHits.getSearchHits().size();
			//define has next
			this.hasNext = (count < searchHits.getTotalHits());
			// if has next, add next values
			if (!searchHits.getSearchHits().isEmpty()){
				this.lastSortValues = searchHits.getSearchHits().get(searchHits.getSearchHits().size()-1).getSortValues();
			}
			//re-affirm pit
			this.pit = searchHits.getPointInTimeId();
			//return search hits
			return searchHits.getSearchHits().stream().map(SearchHit::getContent).toList();
		}
	}


}
