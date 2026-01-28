package com.senolys.com3t.service;

import co.elastic.clients.elasticsearch._types.FieldSort;
import co.elastic.clients.elasticsearch._types.FieldValue;
import co.elastic.clients.elasticsearch._types.SortOptions;
import co.elastic.clients.elasticsearch._types.SortOrder;
import co.elastic.clients.elasticsearch._types.query_dsl.Query;
import co.elastic.clients.elasticsearch._types.query_dsl.*;
import com.google.common.collect.Lists;
import com.senolys.com3t.input.analysis.model.DocumentRecord;
import com.senolys.com3t.migration.model.out.MigrationAttribute;
import com.senolys.com3t.migration.model.out.MigrationEntity;
import com.senolys.com3t.migration.model.out.ModelObject;
import com.senolys.com3t.migration.model.out.OntologyVocabulary;
import com.senolys.com3t.model.dto.MigrationEntityDTO;
import com.senolys.com3t.model.dto.MigrationEntitySearchDTO;
import jakarta.transaction.Transactional;
import org.apache.commons.math3.util.Pair;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.elasticsearch.client.elc.NativeQuery;
import org.springframework.data.elasticsearch.client.elc.NativeQueryBuilder;
import org.springframework.data.elasticsearch.core.*;
import org.springframework.data.elasticsearch.core.mapping.IndexCoordinates;
import org.springframework.data.elasticsearch.core.query.*;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.*;

import static org.springframework.data.elasticsearch.client.elc.Queries.matchAllQuery;

@Service
@Transactional
public class ModelObjectStorageService {

	private static final Duration PIT_DURATION = Duration.ofMinutes(1);

	@Value("${com3t.elastic.chunk.size}")
	private int PAGE_SIZE;

	@Autowired
	private ElasticsearchOperations searchOperations;

//	@Autowired
//	private ModelObjectRepository repository;

	private final Logger logger = LoggerFactory.getLogger(ModelObjectStorageService.class);


	public void deleteByProjectId(String projectId) {
		logger.info("[COM3T] Deleting all model objects for project: {}", projectId);
		Query query;
		if(projectId.contains("-")){
			query = TermQuery.of(q-> q.field("project.keyword").value(projectId))._toQuery();
		}else {
			query = TermQuery.of(q-> q.field("project").value(projectId))._toQuery();
		}

		NativeQueryBuilder queryBuilder = NativeQuery.builder()
				.withSourceFilter(new FetchSourceFilterBuilder().withIncludes().build())
				.withQuery(query);

//		repository.deleteByProject(projectId);
		try{
			searchOperations.delete(queryBuilder.build(), MigrationEntity.class);
		}catch (Exception e){
			try{
				Thread.sleep(10000);
			}catch (Exception eb){
			}finally {
				searchOperations.delete(queryBuilder.build(), MigrationEntity.class);
			}
		}
	}


	/**
	 * Creates a DTO designed to display items in a list
	 *
	 * @param entity
	 * @return
	 */
	private MigrationEntitySearchDTO createSearchDTO(MigrationEntity entity) {
		MigrationEntitySearchDTO.Builder builder = new MigrationEntitySearchDTO.Builder(entity.getId(), entity.getType());
		//add attributes
		entity.getAttributes().forEach(it -> {
			if (it.getType().equals(OntologyVocabulary.titleOfTheWork.name())) {
				builder.setTitle(it.getData());
			}
		});
		return builder.build();
	}


	/**
	 * Creates a DTO designed to display an item in detail
	 *
	 * @param entity
	 * @return
	 */
	private MigrationEntityDTO createDTO(MigrationEntity entity) {
		return createDTO(entity, 1);
	}

	/**
	 * Creates a DTO designed to display an item in detail
	 *
	 * @param entity
	 * @return
	 */
	private MigrationEntityDTO createDTO(MigrationEntity entity, int depth) {

		MigrationEntityDTO.Builder builder = new MigrationEntityDTO.Builder(entity.getId(), entity.getType());
		//add attributes
		entity.getAttributes().forEach(it -> {
			builder.addAttribute(it.getType(), it.getData());

			if (it.getType().equals(OntologyVocabulary.titleOfTheWork.name())) {
				builder.setTitle(it.getData());
			}
		});

		if (depth > 0) {
			entity.getRelationships().forEach(it -> {
				MigrationEntity q = findByIdentifier(it.getDestIdentifier());
				if(q != null){
					builder.addRelationship(it.getType(), createDTO(q, depth - 1));
				}else{
					logger.warn("[COM3T] - Entity with identifier "+it.getDestIdentifier()+" was not found");
				}
			});
		}

		return builder.build();
	}

	/**
	 * Return the MigrationEntity having the identifier
	 *
	 * @param identifier
	 * @return
	 */
	private MigrationEntity findByIdentifier(String identifier) {
		return findFirstEntityByOneAttribute("identifier", identifier);
	}

	/**
	 * Finds an element by its id and create a DTO out of it
	 *
	 * @param id the id handled by ES
	 * @return the newly created DTO
	 */
	public MigrationEntityDTO findDTOById(String id) {
		MigrationEntity entity = searchOperations.get(id, MigrationEntity.class);
		if (entity != null) return createDTO(entity);
		return null;
	}

	/**
	 * Finds the first MigrationEntity matching (ES) the attrtibute and its value
	 *
	 * @param attributeName
	 * @param value
	 * @return
	 */
	private MigrationEntity findFirstEntityByOneAttribute(String attributeName, String value) {
		Query query = MatchQuery.of(m -> m.field(attributeName).query(value))._toQuery();
		NativeQuery builtQuery = NativeQuery.builder()
				.withSourceFilter(new FetchSourceFilterBuilder().withIncludes().build()).withQuery(query)
				.withPageable(PageRequest.of(0, 1)).build();
		SearchHits<MigrationEntity> searchForRecords = searchOperations.search(builtQuery, MigrationEntity.class);

		Optional<SearchHit<MigrationEntity>> opt = searchForRecords.stream().findFirst();

		return opt.map(SearchHit::getContent).orElse(null);
	}


	/**
	 * Returns the computed SearchField of the entity
	 * This operation asks regularly the ES db. This operation might be costly on large scale
	 *
	 * @param entity
	 * @return
	 */
	private String computeSearchField(MigrationEntity entity) {
		StringJoiner sj = new StringJoiner(" ");
		if (entity.getType().equals(OntologyVocabulary.WORK.name())) {

			sj.add(entity.getAttribute(OntologyVocabulary.titleOfTheWork));
			sj.add(entity.getIdentifier());

			// Maybe later add other fields
//			if(entity.hasRelationship(OntologyVocabulary.expressionOfWork)){
//				MigrationRelationship expression = Iterables.find(entity.getRelationships(), it -> it.getType().equals(OntologyVocabulary.EXPRESSION.name()));
//				if(expression.hasRelationship(OntologyVocabulary.manifestationOfExpression)){
//					MigrationRelationship manifestation = Iterables.find(expression.getRelationships(), it -> it.getType().equals(OntologyVocabulary.manifestationOfExpression.name()));
//				}
//			}
		}
		return sj.toString();
	}

	/**
	 * Updates in db the searchfield for all migration_entities of type WORK
	 * This operation might be costly on large scale because it queries ES multiple times
	 */
	public void updateSearchFields() {
		int i = 0;
		List<DocumentRecord> entities = new ArrayList<>();
		SearchHits<MigrationEntity> stream;
		logger.info("START - add search field to all ElasticRecords");
		do {
			Query query = matchAllQuery()._toQuery();
			NativeQuery builtQuery = NativeQuery.builder()
					.withSourceFilter(new FetchSourceFilterBuilder().withIncludes().build()).withQuery(query)
					.withPageable(Pageable.ofSize(PAGE_SIZE).withPage(i))
					.withTrackTotalHits(true)
					.build();

			stream = searchOperations.search(builtQuery, MigrationEntity.class);
			logger.info(stream.getSearchHits().size() + " migration_entities to update");

			List<UpdateQuery> updates = new ArrayList<>();
			stream.getSearchHits().forEach(x -> {
				MigrationEntity entity = x.getContent();
				entity.setSearchField(computeSearchField(entity));
				updates.add(UpdateQuery.builder(entity.getId())
						.withDocument(searchOperations.getElasticsearchConverter().mapObject(entity)).build());
			});
			searchOperations.bulkUpdate(updates, MigrationEntity.class);

			logger.info(stream.getSearchHits().size() + " migration_entities updated");

			i++;
		} while (stream.getSearchHits().size() >= PAGE_SIZE);
		logger.info("DONE - add search field to all ElasticRecords");
	}


	/**
	 * Search in database, which entities of project, match their searchField with the search term asked
	 * A pageable is passed to limit the number of results expected to be displayed
	 *
	 * @param term
	 * @param projectId
	 * @param pageable
	 * @return
	 */
	public Page<MigrationEntitySearchDTO> search(String term, String projectId, PageRequest pageable) {

		// try find by identifier first
		MigrationEntity record = findByIdentifier(term);
		if(record != null){
			MigrationEntitySearchDTO dto = createSearchDTO(record);
			List<MigrationEntitySearchDTO> all = new ArrayList<>();
			all.add(dto);
			return new PageImpl<>(all, pageable, 1);
		}

		Query fuzzySearch = FuzzyQuery.of(f -> f.field("search_field").value(term))._toQuery();
		Query wordSearch = MatchQuery.of(m -> m.field("search_field").query(term))._toQuery();
		BoolQuery searchQuery = BoolQuery.of(b -> b.should(fuzzySearch, wordSearch));

		Query projectQuery = TermQuery.of(m -> m.field("project.keyword").value(projectId))._toQuery();
		Query query = BoolQuery.of(q -> q.must(projectQuery, searchQuery._toQuery()))._toQuery();

		NativeQuery builtQuery = NativeQuery.builder()
				.withSourceFilter(new FetchSourceFilterBuilder().withIncludes().build()).withQuery(query)
				.withPageable(Pageable.ofSize(pageable.getPageSize()).withPage(pageable.getPageNumber()))
				.withMaxResults(PAGE_SIZE)
				.build();

		SearchHits<MigrationEntity> results = searchOperations
				.search(builtQuery, MigrationEntity.class);


		List<MigrationEntity> entities = results.getSearchHits().stream().map(SearchHit::getContent).toList();

		List<MigrationEntitySearchDTO> entitiesDTO = entities.stream().map(this::createSearchDTO).toList();

		return new PageImpl<>(entitiesDTO, pageable, results.getTotalHits());
	}

	/**
	 * Save the list of entities to the ES db for a project
	 * Automatically chunk the API calls to avoid network errors or ES limit breaches
	 *
	 * @param objects
	 * @param projectId
	 * @return
	 */
	public List<IndexedObjectInformation> saveMigrationObjects(List<MigrationEntity> objects, String projectId) {
		//add projectId before saving
		objects.forEach(it -> {
			it.setProject(projectId);
			it.setSearchField(computeSearchField(it));
		});

		//batch'em !
		List<IndexedObjectInformation> indexedDocuments = new ArrayList<>();
		List<IndexQuery> queries = objects.stream().map(object -> new IndexQueryBuilder()
						.withOpType(null)
						.withObject(object).build())
				.toList();
		Collection<List<IndexQuery>> chunkedQueries = Lists.partition(queries, PAGE_SIZE);

		//save
		int i = 0;
		for (List<IndexQuery> list : chunkedQueries) {
			i++;
			logger.info(String.format("Saving %d migrationObjects in ES (chunk %d/%d)", list.size(), i, chunkedQueries.size()));
			indexedDocuments.addAll(searchOperations.bulkIndex(
					list,
					BulkOptions.builder().withRefreshPolicy(RefreshPolicy.WAIT_UNTIL).build(),
					ModelObject.class));
		}
		return indexedDocuments;
	}

	/**
	 * Provide an iterator to go through every project entity of specified type
	 *
	 * @param projectId
	 * @param type
	 * @return
	 */
	public List<MigrationEntity> getMigrationEntities(String projectId, @Nullable String type) {
		PitIterator iterator = (type == null) ? iteratorByProject(projectId) : iteratorByProjectAndType(projectId, type);
		List<MigrationEntity> entities = new ArrayList<>();
		do {
			entities.addAll(iterator.next());
		} while (iterator.hasNext());
		return entities;
	}

	/**
	 * Provide an iterator to go through every project entity of specified type
	 *
	 * @param projectId
	 * @return
	 */
	public List<MigrationEntity> getMigrationEntities(String projectId) {
		PitIterator iterator = iteratorByProject(projectId);
		List<MigrationEntity> entities = new ArrayList<>();
		do {
			entities.addAll(iterator.next());
		} while (iterator.hasNext());
		return entities;
	}

	/**
	 * @param projectId
	 * @param type
	 * @param blockingKey
	 * @return
	 */
	public List<Pair<String, String>> getIdBlockingKeyPairs(String projectId, String type, String blockingKey) {
//		System.out.println(String.format("getIdBlockingKeyPairs(%s, %s, %s)", projectId, type, blockingKey));
		PitIterator iterator = iteratorByProjectAndType(projectId, type);
		List<Pair<String, String>> pairs = new ArrayList<>();
		do {
			List<MigrationEntity> entities = iterator.next();
//			System.out.println("entities : "+entities.size());
			entities.forEach(migrationEntity -> {
				Optional<MigrationAttribute> attributeOpt = migrationEntity.getAttributes().stream()
						.filter(x -> Objects.equals(x.getIdentifier(), blockingKey))
						.findFirst();
				attributeOpt.ifPresent(attribute -> pairs.add(new Pair<>(migrationEntity.getId(), attribute.getData())));
			});
		} while (iterator.hasNext());
		System.out.println(String.format("Return of getIdBlockingKeyPairs() size : %d", pairs.size()));
		return pairs;
	}


	/**
	 * Fetch all entities with the specified identifier
	 *
	 * @param ids
	 * @return
	 */
	public List<MigrationEntity> findAllByIds(List<String> ids) {
		List<MigrationEntity> entities = new ArrayList<>();
		List<FieldValue> fieldValues = ids.stream().map(FieldValue::of).toList();
		List<List<FieldValue>> chunkedFieldValues = Lists.partition(fieldValues, PAGE_SIZE);

		for (List<FieldValue> fv : chunkedFieldValues) {
			Query query = TermsQuery.of(m -> m.field("_id").terms(TermsQueryField.of(t -> t.value(fv))))._toQuery();
			NativeQueryBuilder queryBuilder = NativeQuery.builder()
					.withPageable(Pageable.ofSize(PAGE_SIZE))
					.withSourceFilter(new FetchSourceFilterBuilder().withIncludes().build()).withQuery(query);
			SearchHits<MigrationEntity> a = searchOperations.search(queryBuilder.build(), MigrationEntity.class);
			for (SearchHit<MigrationEntity> migrationEntitySearchHit : a) {
				entities.add(migrationEntitySearchHit.getContent());
			}
		}
		return entities;
	}


	/**
	 * Find Document records belonging by a project. Uses PointInTime API to fetch results by batches of size PAGE_SIZE
	 * <p>
	 * If type is null, then no filtering on the entities type
	 *
	 * @param projectId
	 * @param pit
	 * @param type
	 * @return
	 */
	private SearchHits<MigrationEntity> getMigrationEntitiesPIT(String projectId, String pit, List<Object> searchAfter, @Nullable String type) {
		if (pit == null) {
			logger.info("Creating PIT");
			pit = searchOperations.openPointInTime(IndexCoordinates.of("migration_object"), PIT_DURATION);
			logger.info("PIT was created: " + pit);
		}

		Query query;
		Query projectQuery;
		if (projectId.contains("-")) {
			projectQuery = TermQuery.of(m -> m.field("project.keyword").value(projectId))._toQuery();
		} else {
			projectQuery = TermQuery.of(m -> m.field("project").value(projectId))._toQuery();
		}

//		System.out.println(projectQuery);
//		System.out.println(projectQuery.toString());

		if (type == null) {
			query = BoolQuery.of(b -> b.filter(projectQuery))._toQuery();
		} else {
			Query t = TermQuery.of(m -> m.field("type.keyword").value(type))._toQuery();
			query = BoolQuery.of(b -> b.filter(projectQuery, t))._toQuery();
		}

//		System.out.println(query);
//		System.out.println(query.toString());

		NativeQueryBuilder queryBuilder = NativeQuery.builder()
				.withPageable(Pageable.ofSize(PAGE_SIZE))
				.withSort(SortOptions.of(n -> n.field(FieldSort.of(f -> f.field("identifier.keyword").order(SortOrder.Asc)))))
				.withSourceFilter(new FetchSourceFilterBuilder().withIncludes().build()).withQuery(query)
				.withPointInTime(new org.springframework.data.elasticsearch.core.query.Query.PointInTime(pit, PIT_DURATION))
				.withTrackTotalHits(true);

//		System.out.println(queryBuilder);
//		System.out.println(queryBuilder.toString());

		if (searchAfter != null) {
			queryBuilder.withSearchAfter(searchAfter);
		}

		SearchHits<MigrationEntity> ret;
		NativeQuery finalQuery = queryBuilder.build();
//		System.out.println(finalQuery.toString());
		try {
			ret = searchOperations.search(finalQuery, MigrationEntity.class);
//			System.out.println("searchhits first try"+ret.getSearchHits().size());
		} catch (Exception e) {
			//retry
			ret = searchOperations.search(finalQuery, MigrationEntity.class);
		}
		return ret;
	}

	/**
	 * Get an iterator of batches of migration entities by project and by type
	 * <p>
	 * If type is null, then migration entities of any type will be selected
	 *
	 * @param projectId
	 * @param type
	 * @return
	 */
	public PitIterator iteratorByProjectAndType(String projectId, @Nullable String type) {
		assert projectId != null;
		return new PitIterator(projectId, type);
	}

	/**
	 * Get an iterator of batches of Document Records
	 *
	 * @param projectId
	 * @return
	 */
	public PitIterator iteratorByProject(String projectId) {
		return iteratorByProjectAndType(projectId, null);
	}

	public void deleteAllMigrationObjects() {
		logger.info("[COMET] - info: Deleting all migration objects...");
//		repository.deleteAll();
		try{
			searchOperations.delete(org.springframework.data.elasticsearch.core.query.Query.findAll(), MigrationEntity.class);
		}catch (Exception e ){
			try {
				Thread.sleep(10000);
			} catch (InterruptedException ex) {
				throw new RuntimeException(ex);
			}finally {
				searchOperations.delete(org.springframework.data.elasticsearch.core.query.Query.findAll(), MigrationEntity.class);
			}
		}
	}


	public class PitIterator implements Iterator<List<MigrationEntity>>, AutoCloseable {

		private final String projectId;
		private String pit = null;
		private List<Object> lastSortValues = null;
		private boolean hasNext = true;
		private long count = 0;

		private final String type;

		private final List<MigrationEntity> next = new ArrayList<>();

		public PitIterator(String projectId, String type) {
			this.projectId = projectId;
			this.type = type;
		}


		@Override
		public boolean hasNext() {
			if (!hasNext) {
				searchOperations.closePointInTime(pit);
				logger.info("PIT was closed");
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
		public List<MigrationEntity> next() {
			logger.info("Iterate over ME (current count = " + count + ")");
			//get hits based on research
			SearchHits<MigrationEntity> searchHits = getMigrationEntitiesPIT(projectId, pit, lastSortValues, type);
			//update total
			count += searchHits.getSearchHits().size();
			//define has next
			this.hasNext = (count < searchHits.getTotalHits());
//			System.out.println("this.hasNext" + this.hasNext);
			// if has next, add next values
			if (this.hasNext) {
				this.lastSortValues = searchHits.getSearchHits().get(searchHits.getSearchHits().size() - 1).getSortValues();
			}
			//re-affirm pit
			this.pit = searchHits.getPointInTimeId();
			//return search hits
			return searchHits.getSearchHits().stream().map(SearchHit::getContent).toList();
		}
	}
}
