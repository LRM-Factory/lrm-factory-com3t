package com.senolys.com3t.util;

import com.senolys.com3t.storage.elastic.ElasticEntity;
import com.senolys.com3t.storage.elastic.ElasticEquivalence;
import com.senolys.com3t.storage.elastic.ElasticRecord;
import org.springframework.data.elasticsearch.core.ElasticsearchOperations;
import org.springframework.data.elasticsearch.core.document.Document;

public class ElasticUtil {

    public static void refreshIndex(ElasticsearchOperations elasticsearchOperations) {
        elasticsearchOperations.indexOps(ElasticRecord.class).refresh();
        elasticsearchOperations.indexOps(ElasticEntity.class).refresh();
    }

    public static void initMapping(ElasticsearchOperations elasticsearchOperations){
        Document doc = elasticsearchOperations.indexOps(ElasticEntity.class).createMapping();
        elasticsearchOperations.indexOps(ElasticEntity.class).putMapping(doc);
        doc = elasticsearchOperations.indexOps(ElasticEquivalence.class).createMapping();
        elasticsearchOperations.indexOps(ElasticEquivalence.class).putMapping(doc);
        doc = elasticsearchOperations.indexOps(ElasticRecord.class).createMapping();
        elasticsearchOperations.indexOps(ElasticRecord.class).putMapping(doc);
    }
}
