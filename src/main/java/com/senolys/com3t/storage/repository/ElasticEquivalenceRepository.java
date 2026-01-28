package com.senolys.com3t.storage.repository;

import com.senolys.com3t.storage.elastic.ElasticEquivalence;
import com.senolys.com3t.storage.elastic.ElasticRecord;
import io.swagger.v3.oas.annotations.Hidden;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;
import org.springframework.stereotype.Repository;

//@Repository
//@Hidden
//public interface ElasticEquivalenceRepository extends ElasticsearchRepository<ElasticEquivalence, String> {
//
//	void deleteByProjectIdAndType(String projectId, String type);
//	void deleteByProjectId(String projectId);
//}