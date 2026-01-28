package com.senolys.com3t.service;

import co.elastic.clients.elasticsearch._types.query_dsl.*;
import com.google.common.collect.Lists;
import com.senolys.com3t.model.enums.EntityType;
import com.senolys.com3t.storage.elastic.ElasticEquivalence;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.elasticsearch.client.elc.NativeQuery;
import org.springframework.data.elasticsearch.core.ElasticsearchOperations;
import org.springframework.data.elasticsearch.core.IndexedObjectInformation;
import org.springframework.data.elasticsearch.core.RefreshPolicy;
import org.springframework.data.elasticsearch.core.SearchHitsIterator;
import org.springframework.data.elasticsearch.core.query.BulkOptions;
import org.springframework.data.elasticsearch.core.query.FetchSourceFilterBuilder;
import org.springframework.data.elasticsearch.core.query.IndexQuery;
import org.springframework.data.elasticsearch.core.query.IndexQueryBuilder;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

@Service
public class EquivalenceStorageService {
	@Value("${com3t.elastic.chunk.size}")
	private int PAGE_SIZE;

	@Autowired
	private ElasticsearchOperations elasticsearchOperations;

//	@Autowired
//	private ElasticEquivalenceRepository repository;

	private final Logger logger = LoggerFactory.getLogger(EquivalenceStorageService.class);

	public List<IndexedObjectInformation> saveEquivalences(List<ElasticEquivalence> objects){

		//batch'em !
		List<IndexedObjectInformation> indexedDocuments = new ArrayList<>();
		List<IndexQuery> queries = objects.stream().map(object -> new IndexQueryBuilder()
						.withObject(object).build())
				.toList();
		Collection<List<IndexQuery>> chunkedQueries = Lists.partition(queries, PAGE_SIZE);
		//save
		for (List<IndexQuery> list : chunkedQueries) {
			indexedDocuments.addAll(elasticsearchOperations.bulkIndex(
					list,
					BulkOptions.builder().withRefreshPolicy(RefreshPolicy.WAIT_UNTIL).build(),
					ElasticEquivalence.class));
		}
		return indexedDocuments;
	}

	public Map<String, String> getEquivalenceMap(String projectId) {
		Map<String, String> equivalences = new HashMap<>();
		Query query = TermQuery.of(m -> m.field("projectId").value(projectId))._toQuery();
		NativeQuery builtQuery = NativeQuery.builder()
				.withSourceFilter(new FetchSourceFilterBuilder().withIncludes().build()).withQuery(query)
				.build();

		SearchHitsIterator<ElasticEquivalence> stream = elasticsearchOperations
				.searchForStream(builtQuery, ElasticEquivalence.class);

		while (stream.hasNext()){
			ElasticEquivalence equivalence = stream.next().getContent();
			equivalences.put(equivalence.getId(), equivalence.getUniqueId());
		}
		stream.close();
		return equivalences;
	}

	public void deleteEquivalences(String projectId){
		logger.info("[COMET] - Deleting equivalences entities...");
		Query query = TermQuery.of(q -> q.field("projectId").value(projectId))._toQuery();
		NativeQuery builtQuery = NativeQuery.builder()
				.withSourceFilter(new FetchSourceFilterBuilder().withIncludes().build()).withQuery(query).build();
		try{
			elasticsearchOperations.delete(builtQuery, ElasticEquivalence.class);
		}catch (Exception e){
			try {
				Thread.sleep(10000);
			} catch (InterruptedException ex) {
				throw new RuntimeException(ex);
			}finally {
				elasticsearchOperations.delete(builtQuery, ElasticEquivalence.class);
			}
		}

//		repository.deleteByProjectId(projectId);
	}

	public void deleteEquivalences(String projectId, EntityType type){
		assert type != EntityType.ALL;

		Query t1 = TermQuery.of(t->t.field(projectId).value(projectId))._toQuery();
		Query t2 = TermQuery.of(t-> t.field("type").value(type.name()))._toQuery();
		BoolQuery b1 = BoolQuery.of(b->b.filter(Arrays.asList(t1, t2)));
		Query query = Query.of(q->q.bool(b1));
		logger.info(String.format("[COMET] - DEDUPLICATION: Deleting equivalences of type %s for project %s", type.name(), projectId));
		NativeQuery builtQuery = NativeQuery.builder()
				.withSourceFilter(new FetchSourceFilterBuilder().withIncludes().build()).withQuery(query).build();

		try{
			elasticsearchOperations.delete(builtQuery, ElasticEquivalence.class);
		}catch (Exception e){
			try {
				Thread.sleep(10000);
			} catch (InterruptedException ex) {
				throw new RuntimeException(ex);
			}finally {
				elasticsearchOperations.delete(builtQuery, ElasticEquivalence.class);
			}
		}
//		repository.deleteByProjectIdAndType(projectId, type.name());
	}

	public void deleteAllEquivalences(){
		logger.info("[COMET] - info: Deleting equivalences entities...");
//		repository.deleteAll();

		try{
			elasticsearchOperations.delete(org.springframework.data.elasticsearch.core.query.Query.findAll(), ElasticEquivalence.class);
		}catch (Exception e){
			try {
				Thread.sleep(10000);
			} catch (InterruptedException ex) {
				throw new RuntimeException(ex);
			}finally {
				elasticsearchOperations.delete(org.springframework.data.elasticsearch.core.query.Query.findAll(), ElasticEquivalence.class);
			}
		}

	}
}
