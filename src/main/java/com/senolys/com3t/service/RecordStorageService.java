package com.senolys.com3t.service;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch._types.FieldSort;
import co.elastic.clients.elasticsearch._types.SortOptions;
import co.elastic.clients.elasticsearch._types.SortOrder;
import co.elastic.clients.elasticsearch._types.aggregations.Aggregate;
import co.elastic.clients.elasticsearch._types.aggregations.StringTermsAggregate;
import co.elastic.clients.elasticsearch._types.aggregations.StringTermsBucket;
import co.elastic.clients.elasticsearch._types.aggregations.TermsAggregation;
import co.elastic.clients.elasticsearch._types.query_dsl.*;
import co.elastic.clients.elasticsearch._types.query_dsl.Query;
import co.elastic.clients.elasticsearch._types.query_dsl.QueryBuilders;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.collect.Lists;
import com.senolys.com3t.input.analysis.model.Datafield;
import com.senolys.com3t.input.analysis.model.DocumentRecord;
import com.senolys.com3t.input.analysis.model.Subfield;
import com.senolys.com3t.model.dto.RecordSearchDTO;
import com.senolys.com3t.storage.elastic.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.*;
import org.springframework.data.elasticsearch.client.elc.*;
import org.springframework.data.elasticsearch.core.*;
import org.springframework.data.elasticsearch.core.mapping.IndexCoordinates;
import org.springframework.data.elasticsearch.core.query.*;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

import static org.springframework.data.elasticsearch.client.elc.Queries.matchAllQuery;

@Service
@Transactional
public class RecordStorageService {

    private static final Duration PIT_DURATION = Duration.ofHours(1);
    @Value("${com3t.elastic.chunk.size}")
    private int PAGE_SIZE;

    public static final int ELASTIC_SEARCH_TIMEOUT = 60;
    private static final String ELASTIC_RECORD_INDEX = "elasticrecordindex";
    private static final int DEFAULT_PAGE_SIZE = 50;

    @Autowired
    private ElasticsearchClient searchClient;

    @Autowired
    private ElasticsearchOperations elasticsearchOperations;

//	@Autowired
//	private ElasticRecordRepository repository;

    private final Logger logger = LoggerFactory.getLogger(RecordStorageService.class);


    /**
     * Save a DocumentRecord into database (after being converted into an internal
     * ElasticRecord)
     *
     * @param record
     * @return
     */
    public String saveDocumentRecord(DocumentRecord record, String project) {
        ElasticRecord elasticRecord = createElasticRecordFromDocumentRecord(record, project);
        return createElasticRecordIndex(elasticRecord);
    }

    /**
     * Save a list of DocumentRecords into database after being converted into internal ElasticRecords)
     *
     * @param records
     * @param project
     * @return
     */
    public List<IndexedObjectInformation> saveDocumentRecords(List<DocumentRecord> records, String project) {
        List<ElasticRecord> eRecords = new ArrayList<>();
        logger.info("Convert Document records in Elastic records");
        for (DocumentRecord record : records) {
            eRecords.add(createElasticRecordFromDocumentRecord(record, project));
        }
        logger.info("Convert Document records in Elastic records: done");
        return createElasticRecordsIndex(eRecords);
    }

    /**
     * Generate an internal ElasticRecord from a domain DocumentRecord
     *
     * @param record
     * @return
     */
    private ElasticRecord createElasticRecordFromDocumentRecord(DocumentRecord record, String project) {
        ElasticRecord elasticRecord = new ElasticRecord();
        elasticRecord.setId(UUID.randomUUID().toString());
        elasticRecord.setRecordId(String.valueOf(record.getId()));
        elasticRecord.setProject(project);
        elasticRecord.setSearchField(record.getSearchField());

        //Create and fill list of datafields
        List<ElasticDatafield> datafields = new ArrayList<>();
        for (Datafield datafield : record.getDatafields()) {
            ElasticDatafield edf = new ElasticDatafield();
            edf.setTag(datafield.getTag());

            //Create and fill list of subfields
            List<ElasticSubfield> subfields = new ArrayList<>();
            for (Subfield subfield : datafield.getSubfields()) {
                String code = datafield.getTag().concat(subfield.getCode() != null ? "$" + subfield.getCode() : "");
                subfields.add(new ElasticSubfield(subfield.getCode(), subfield.getData()));
                if (code.equals("200$a")) {
                    elasticRecord.setTitle(subfield.getData());
                }
            }
            edf.setSubfields(subfields);
            // add subfields to datafield
            datafields.add(edf);
        }
        // add datafields to record
        elasticRecord.setDatafields(datafields);

        return elasticRecord;
    }

    private DocumentRecord createDocumentRecordFromElasticRecord(ElasticRecord elasticRecord) {
        return new DocumentRecord(elasticRecord);
    }

    /**
     * Save an elastic Record internal POJO into database
     *
     * @param record
     * @return
     */
    private String createElasticRecordIndex(ElasticRecord record) {

        IndexQuery indexQuery = new IndexQueryBuilder().withId(record.getId()).withOpType(null)
                .withObject(record).build();
        String documentId = elasticsearchOperations.index(indexQuery, IndexCoordinates.of(ELASTIC_RECORD_INDEX));
        return documentId;
    }

    /**
     * Save a bulk of elastic records
     *
     * @param records
     * @return
     */
    private List<IndexedObjectInformation> createElasticRecordsIndex(List<ElasticRecord> records) {
        logger.info("[COM3T] - Create elastic records index");
        List<IndexQuery> queries = records.stream().map(record -> new IndexQueryBuilder()
                        .withId(record.getId())
                        .withOpType(null)
                        .withObject(record).build())
                .toList();

        List<IndexedObjectInformation> indexedDocuments = new ArrayList<>();
        Collection<List<IndexQuery>> chunkedQueries = Lists.partition(queries, PAGE_SIZE);
        logger.info("[COM3T] - Loading records into ES");
        for (List<IndexQuery> list : chunkedQueries) {
            indexedDocuments.addAll(elasticsearchOperations.bulkIndex(
                    list,
                    BulkOptions.builder().withRefreshPolicy(RefreshPolicy.WAIT_UNTIL).build(),
                    IndexCoordinates.of(ELASTIC_RECORD_INDEX)));
        }
        logger.info("[COMET] - Create elastic records index: done");
        return indexedDocuments;
    }

    /**
     * Search ElasticRecords from database by One attribute and produce DocumentRecord on the fly
     *
     * @param attributeName the attribute name
     * @param value         its value
     * @param page          the page number to fetch
     * @param pageSize      the number of search results in the page
     * @return
     * @see com.senolys.com3t.service.RecordStorageService#extractDocumentRecordsFromSearchByOneAttribute(String, String)
     */
    public List<DocumentRecord> extractDocumentRecordsFromSearchByOneAttribute(
            String attributeName, String value, int page, int pageSize
    ) {
        List<DocumentRecord> results = new ArrayList<DocumentRecord>();
        Query query = MatchQuery.of(m -> m.field(attributeName).query(value))._toQuery();
        NativeQuery builtQuery = NativeQuery.builder()
                .withSourceFilter(new FetchSourceFilterBuilder().withIncludes().build()).withQuery(query)
                .withPageable(PageRequest.of(page, pageSize)).build();

        AbstractElasticsearchTemplate template = (AbstractElasticsearchTemplate) elasticsearchOperations;

        SearchHits<ElasticRecord> searchForRecords = elasticsearchOperations.search(builtQuery, ElasticRecord.class,
                IndexCoordinates.of(ELASTIC_RECORD_INDEX));


        searchForRecords.forEach(searchHit -> {
            ElasticRecord elasticRecord = searchHit.getContent();
            DocumentRecord record = createDocumentRecordFromElasticRecord(elasticRecord);
            results.add(record);

        });

        return results;
    }

    /**
     * Search ElasticRecords from database by One attribute and produce DocumentRecord on the fly
     * The default page is 0, the default pageSize is {@link com.senolys.com3t.service.RecordStorageService#DEFAULT_PAGE_SIZE}
     *
     * @param attributeName the attribute name
     * @param value         its value
     * @return
     * @see com.senolys.com3t.service.RecordStorageService#extractDocumentRecordsFromSearchByOneAttribute(String, String)
     */
    public List<DocumentRecord> extractDocumentRecordsFromSearchByOneAttribute(String attributeName, String value) {
        return extractDocumentRecordsFromSearchByOneAttribute(attributeName, value, 0, DEFAULT_PAGE_SIZE);
    }

    /**
     * Return a list of ElasticRecord from one attribute search in database
     *
     * @param attributeName the attribute name
     * @param value         its value
     * @param page          the page number to fetch
     * @param pageSize      the number of search results in the page
     * @return a list of elastic records
     * @see com.senolys.com3t.service.RecordStorageService#findRecordsByOneAttribute(String, String)
     */
    public List<ElasticRecord> findRecordsByOneAttribute(String attributeName, String value, int page, int pageSize) {
        List<ElasticRecord> results = new ArrayList<>();
        Query query = MatchQuery.of(m -> m.field(attributeName).query(value))._toQuery();
        NativeQuery builtQuery = NativeQuery.builder()
                .withSourceFilter(new FetchSourceFilterBuilder().withIncludes().build()).withQuery(query)
                .withPageable(PageRequest.of(page, pageSize)).build();
        SearchHits<ElasticRecord> searchForRecords = elasticsearchOperations.search(builtQuery, ElasticRecord.class,
                IndexCoordinates.of(ELASTIC_RECORD_INDEX));

        searchForRecords.forEach(searchHit -> {

            ElasticRecord elasticRecord = searchHit.getContent();
            results.add(elasticRecord);

        });

        return results;
    }


    /**
     * Return a list of ElasticRecord from one attribute search in database.
     * The default page is 0, the default pageSize is {@link com.senolys.com3t.service.RecordStorageService#DEFAULT_PAGE_SIZE}
     *
     * @param attributeName the attribute name
     * @param value         its value
     * @return a list of elastic records
     * @see com.senolys.com3t.service.RecordStorageService#findRecordsByOneAttribute(String, String, int, int)
     */
    public List<ElasticRecord> findRecordsByOneAttribute(String attributeName, String value) {
        return findRecordsByOneAttribute(attributeName, value, 0, DEFAULT_PAGE_SIZE);
    }


    /**
     * Search for records according to several attributes. Strict means all
     * attributes must match
     *
     * @param attributes
     * @param isStrict
     * @return
     */
    public List<ElasticRecord> findRecordsByMultipleAttribute(Map<String, String> attributes, Boolean isStrict) {

        List<ElasticRecord> results = new ArrayList<ElasticRecord>();
        BoolQuery.Builder boolQueryBuilder = QueryBuilders.bool();

        for (var attribute : attributes.entrySet()) {
            Query query = MatchQuery.of(m -> m.field(attribute.getKey()).query(attribute.getValue()))._toQuery();
            if (isStrict) {
                boolQueryBuilder.filter(query); // do not consider the score, the matches must be stricts
            } else {
                boolQueryBuilder.should(query); // consider the global score for approx match
            }
        }
        Query query = new Query(boolQueryBuilder.build());
        NativeQuery builtQuery = NativeQuery.builder()
                .withSourceFilter(new FetchSourceFilterBuilder().withIncludes().build()).withQuery(query).build();

        SearchHits<ElasticRecord> searchForRecords = elasticsearchOperations.search(builtQuery, ElasticRecord.class,
                IndexCoordinates.of(ELASTIC_RECORD_INDEX));

        searchForRecords.forEach(searchHit -> {

            ElasticRecord elasticRecord = searchHit.getContent();
            results.add(elasticRecord);

        });

        return results;
    }

    /**
     * Remove all internal records from database
     */
    public void deleteAllElasticRecords() {
        elasticsearchOperations.delete(elasticsearchOperations.matchAllQuery(), ElasticRecord.class,
                IndexCoordinates.of(ELASTIC_RECORD_INDEX));
//		repository.deleteAll();
    }

    /**
     * Remove all internal records from database
     */
    public void deleteElasticRecordsByProject(String projectId) {
        Query query = TermQuery.of(q -> q.field("project.keyword").value(projectId))._toQuery();
        if (projectId.contains("-")) {
            query = TermQuery.of(q -> q.field("project.keyword").value(projectId))._toQuery();
        } else {
            query = TermQuery.of(q -> q.field("project").value(projectId))._toQuery();
        }

        NativeQuery builtQuery = NativeQuery.builder()
                .withSourceFilter(new FetchSourceFilterBuilder().withIncludes().build())
                .withQuery(query)
                .build();
        try {
            elasticsearchOperations.delete(builtQuery, ElasticRecord.class,
                    IndexCoordinates.of(ELASTIC_RECORD_INDEX));
        } catch (Exception e) {
            try {
                Thread.sleep(3000);
            } catch (InterruptedException ex) {
                throw new RuntimeException(ex);
            } finally {
                elasticsearchOperations.delete(builtQuery, ElasticRecord.class,
                        IndexCoordinates.of(ELASTIC_RECORD_INDEX));
            }
        }
        //repository.deleteByProject(projectId);
    }

    /**
     * Find all documents belonging to a project
     *
     * @param projectId
     * @return
     */
    public List<DocumentRecord> findAllDocumentRecordsByProject(String projectId) {
        logger.info(String.format("[COMET] - Loading document records for project %s", projectId));
        PitIterator iterator = iteratorByProject(projectId);
        List<DocumentRecord> records = new ArrayList<>();

        do {
            records.addAll(iterator.nextDocumentRecord());
            logger.info("[COM3T] - Fetched " + PAGE_SIZE + " document records (total: " + records.size() + ")");
        } while (iterator.hasNext());

        return records;
    }

    /**
     * Find all documents belonging to a project
     *
     * @param projectId
     * @return
     */
    public List<ElasticRecord> findAllElasticRecordsByProject(String projectId) {
        logger.info(String.format("[COMET] - Loading elastic records for project %s", projectId));
        PitIterator iterator = iteratorByProject(projectId);
        List<ElasticRecord> records = new ArrayList<>();
        do {
            records.addAll(iterator.nextElasticRecord());
        } while (iterator.hasNext());

        return records;
    }


    /**
     * Find Document records belonging by a project. Uses PointInTime API to fetch results by btaches of size PAGE_SIZE
     *
     * @param projectId
     * @param pit
     * @return
     */
    private SearchHits<ElasticRecord> searchDocumentRecordsByProjectPIT(String projectId, String pit, List<Object> searchAfter) {
        if (pit == null) {
            pit = elasticsearchOperations.openPointInTime(IndexCoordinates.of(ELASTIC_RECORD_INDEX), PIT_DURATION);
        }

        Query query = TermQuery.of(m -> m.field("project.keyword").value(projectId))._toQuery();
        NativeQueryBuilder queryBuilder = NativeQuery.builder()
                .withPageable(Pageable.ofSize(PAGE_SIZE))
                .withSort(SortOptions.of(n -> n.field(FieldSort.of(f -> f.field("id").order(SortOrder.Asc)))))
                .withSourceFilter(new FetchSourceFilterBuilder().withIncludes().build()).withQuery(query)
                .withPointInTime(new org.springframework.data.elasticsearch.core.query.Query.PointInTime(pit, PIT_DURATION))
                .withTrackTotalHits(true);

        if (searchAfter != null) {
            queryBuilder.withSearchAfter(searchAfter);
        }
        NativeQuery newQuery = queryBuilder.build();
        try {
            return elasticsearchOperations.search(queryBuilder.build(), ElasticRecord.class);
        } catch (Exception e) {
            logger.error("Error executing Elasticsearch query: " + newQuery.getQuery().toString(), e);
            logger.error("ProjectId: " + projectId);
            logger.error("Index: " + ELASTIC_RECORD_INDEX);
            // Log the mapping of the index
            try {
                Map<String, Object> mapping = elasticsearchOperations.indexOps(IndexCoordinates.of(ELASTIC_RECORD_INDEX)).getMapping();
                logger.error("Index mapping: " + convertMappingToString(mapping));

            } catch (Exception mappingException) {
                logger.error("Error fetching index mapping", mappingException);
            }
            throw e;
        }
    }


    /**
     * Get the number of records of this project
     *
     * @param projectId
     * @return
     */
    public long countByProject(String projectId) {
        List<DocumentRecord> records = new ArrayList<>();
        Query query = MatchQuery.of(m -> m.field("project").query(projectId))._toQuery();
        NativeQuery builtQuery = NativeQuery.builder()
                .withSourceFilter(new FetchSourceFilterBuilder().withIncludes().build()).withQuery(query)
                .build();
        return elasticsearchOperations.count(builtQuery, ElasticRecord.class);
    }

    public Map<String, Long> getProjects() {

        TermsAggregation t = TermsAggregation.of(x -> x.field("project.keyword"));
        NativeQuery builtQuery = NativeQuery.builder()
                .withAggregation("unique_project", t._toAggregation())
                .build();

        SearchHits<ElasticRecord> searchHits = elasticsearchOperations.search(builtQuery, ElasticRecord.class);

        ElasticsearchAggregations aggs = (ElasticsearchAggregations) searchHits.getAggregations();

        assert aggs != null;
        ElasticsearchAggregation b = aggs.get("unique_project");
        assert b != null;
        Aggregate c = b.aggregation().getAggregate();
        List<StringTermsBucket> f = ((StringTermsAggregate) c._get()).buckets().array();

        Map<String, Long> projectCounts = new HashMap<>();
        f.forEach(it -> {
            String s = it.key().stringValue();
            long count = it.docCount();
            projectCounts.put(s, count);
        });
        return projectCounts;
    }

    public ElasticRecord findRecordById(String id) {
        return elasticsearchOperations.get(id, ElasticRecord.class);
    }


    /**
     * Get an iterator of batches of Document Records
     *
     * @param projectId
     * @return
     */
    public PitIterator iteratorByProject(String projectId) {
        return new PitIterator(projectId);
    }

    public List<DocumentRecord> findAll() {
        List<DocumentRecord> records = new ArrayList<>();
        Query query = matchAllQuery()._toQuery();
        NativeQuery builtQuery = NativeQuery.builder()
                .withSourceFilter(new FetchSourceFilterBuilder().withIncludes().build()).withQuery(query)
                .build();

        SearchHitsIterator<ElasticRecord> stream = elasticsearchOperations
                .searchForStream(builtQuery, ElasticRecord.class, IndexCoordinates.of(ELASTIC_RECORD_INDEX));

        while (stream.hasNext()) {
            ElasticRecord elasticRecord = stream.next().getContent();
            records.add(createDocumentRecordFromElasticRecord(elasticRecord));
        }
        stream.close();
        return records;
    }


    @Async
    public void updateSearchFieldToAll() {
        int i = 0;
        List<DocumentRecord> records = new ArrayList<>();
        SearchHits<ElasticRecord> stream;
        logger.info("START - add search field to all ElasticRecords");
        do {
            Query query = matchAllQuery()._toQuery();
            NativeQuery builtQuery = NativeQuery.builder()
                    .withSourceFilter(new FetchSourceFilterBuilder().withIncludes().build()).withQuery(query)
                    .withPageable(Pageable.ofSize(PAGE_SIZE).withPage(i))
                    .withTrackTotalHits(true)
                    .build();

            stream = elasticsearchOperations
                    .search(builtQuery, ElasticRecord.class, IndexCoordinates.of(ELASTIC_RECORD_INDEX));

            logger.info(stream.getSearchHits().size() + " records to update");
            stream.getSearchHits().forEach(x -> {
                ElasticRecord rec = x.getContent();
                DocumentRecord record = createDocumentRecordFromElasticRecord(rec);
                rec.setSearchField(record.getSearchField());
                elasticsearchOperations.update(rec);
            });

            logger.info(stream.getSearchHits().size() + " records to updated");

            i++;
        } while (stream.getSearchHits().size() >= PAGE_SIZE);
        logger.info("DONE - add search field to all ElasticRecords");

    }

    public Page<RecordSearchDTO> search(String term, String projectId, boolean strictMode, Pageable pageable) {

        // if the term is the id of a record
        ElasticRecord uniqueRecord = elasticsearchOperations.get(term, ElasticRecord.class);
        if (uniqueRecord != null) {
            List<RecordSearchDTO> records = new ArrayList<>();
            records.add(RecordSearchDTO.of(uniqueRecord));
            return new PageImpl<>(records, pageable, 1);
        }

        Query projectQuery = MatchQuery.of(m -> m.field("project").query(projectId))._toQuery();

        Query searchQuery;
        if (strictMode) {
            // Use match_phrase query for exact phrase match
            searchQuery = MatchPhraseQuery.of(mp -> mp.field("search_field").query(term))._toQuery();
        } else {
            // Use the existing fuzzy and match queries for approximate match
            Query fuzzySearch = FuzzyQuery.of(f -> f.field("search_field").value(term))._toQuery();
            Query wordSearch = MatchQuery.of(m -> m.field("search_field").query(term))._toQuery();
            searchQuery = BoolQuery.of(b -> b.should(fuzzySearch, wordSearch))._toQuery();
        }

        Query q = BoolQuery.of(q1 -> q1.must(projectQuery, searchQuery))._toQuery();

        NativeQuery builtQuery = NativeQuery.builder()
                .withSourceFilter(new FetchSourceFilterBuilder().withIncludes().build()).withQuery(q)
                .withPageable(Pageable.ofSize(pageable.getPageSize()).withPage(pageable.getPageNumber()))
                .build();

        SearchHits<ElasticRecord> results = elasticsearchOperations
                .search(builtQuery, ElasticRecord.class, IndexCoordinates.of(ELASTIC_RECORD_INDEX));

        List<ElasticRecord> records = results.getSearchHits().stream().map(SearchHit::getContent).toList();

        List<RecordSearchDTO> recordsDTO = records.stream().map(RecordSearchDTO::of).collect(Collectors.toList());

        return new PageImpl<>(recordsDTO, pageable, results.getTotalHits());
    }

    public class PitIterator implements AutoCloseable {
        private final String projectId;
        private String pit = null;
        private List<Object> lastSortValues = null;
        private boolean hasNext = true;
        private long count = 0;

        public PitIterator(String projectId) {
            this.projectId = projectId;
        }

        /**
         * Returns whether there is still some resuts
         *
         * @return
         */
        public boolean hasNext() {
            if (!hasNext) {
                close();
                return false;
            }
            return true;
        }
        
        @Override
        public void close() {
            if (pit != null) {
                elasticsearchOperations.closePointInTime(pit);
                pit = null;
                logger.info("PIT was closed");
            }
        }

        /**
         * Returns a new Result object containing all next batch of document records
         *
         * @return
         */
        public List<DocumentRecord> nextDocumentRecord() {
            SearchHits<ElasticRecord> searchHits = searchDocumentRecordsByProjectPIT(projectId, pit, lastSortValues);
            if (searchHits.getSearchHits().isEmpty()) {
                return new ArrayList<>();
            }
            count += searchHits.getSearchHits().size();
            this.hasNext = (count < searchHits.getTotalHits());
            this.lastSortValues = searchHits.getSearchHits().get(searchHits.getSearchHits().size() - 1).getSortValues();
            this.pit = searchHits.getPointInTimeId();
            return searchHits.getSearchHits().stream().map(x -> createDocumentRecordFromElasticRecord(x.getContent())).toList();
        }

        /**
         * Returns a new Result object containing all next batch of document records
         *
         * @return
         */
        public List<ElasticRecord> nextElasticRecord() {
            SearchHits<ElasticRecord> searchHits = searchDocumentRecordsByProjectPIT(projectId, pit, lastSortValues);
            if (searchHits.getSearchHits().isEmpty()) {
                return new ArrayList<>();
            }
            count += searchHits.getSearchHits().size();
            this.hasNext = (count < searchHits.getTotalHits());
            this.lastSortValues = searchHits.getSearchHits().get(searchHits.getSearchHits().size() - 1).getSortValues();
            this.pit = searchHits.getPointInTimeId();
            return searchHits.getSearchHits().stream().map(SearchHit::getContent).toList();
        }
    }

    private String convertMappingToString(Map<String, Object> mapping) {
        try {
            ObjectMapper objectMapper = new ObjectMapper();
            return objectMapper.writeValueAsString(mapping);
        } catch (JsonProcessingException e) {
            logger.error("Error converting mapping to string", e);
            return "Error converting mapping to string";
        }
    }
}
