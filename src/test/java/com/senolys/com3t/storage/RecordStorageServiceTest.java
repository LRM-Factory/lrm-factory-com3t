package com.senolys.com3t.storage;

import com.senolys.com3t.container.AbstractContainerBaseTest;
import com.senolys.com3t.input.analysis.model.Datafield;
import com.senolys.com3t.input.analysis.model.DocumentRecord;
import com.senolys.com3t.service.RecordStorageService;
import com.senolys.com3t.storage.elastic.ElasticRecord;
import com.senolys.com3t.util.ElasticUtil;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.elasticsearch.core.ElasticsearchOperations;
import org.springframework.data.elasticsearch.core.query.Query;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class RecordStorageServiceTest extends AbstractContainerBaseTest {

    @Value("${com3t.elastic.chunk.size}")
    private int PAGE_SIZE;

    @Autowired
    private ElasticsearchOperations elasticsearchOperations;

    @Autowired
    private RecordStorageService service;

    @BeforeEach
    public void beforeEach() {
        ElasticUtil.initMapping(elasticsearchOperations);
        service.deleteAllElasticRecords();
    }

    @AfterEach
    public void afterEach() {
        service.deleteAllElasticRecords();
    }


    @Test
    public void test_delete_all() {
        loadSampleRecords(4, "projecttestone");
        ElasticUtil.refreshIndex(elasticsearchOperations);

        long count = elasticsearchOperations.count(Query.findAll(), ElasticRecord.class);
        assertEquals(4, count);

        service.deleteAllElasticRecords();
        ElasticUtil.refreshIndex(elasticsearchOperations);
        count = elasticsearchOperations.count(Query.findAll(), ElasticRecord.class);
        assertEquals(0, count);
    }

    @Test
    public void test_get_by_project() {
        loadSampleRecords(1000, "projecttestone");
        loadSampleRecords(20, "projecttestone-bis");

        RecordStorageService.PitIterator iter = service.iteratorByProject("projecttestone-bis");
        List<ElasticRecord> rec = new ArrayList<>();
        while (iter.hasNext()) {
            rec.addAll(iter.nextElasticRecord());
        }
        assertEquals(20, rec.size());

        iter = service.iteratorByProject("projecttestone");
        List<DocumentRecord> docs = new ArrayList<>();
        while (iter.hasNext()) {
            docs.addAll(iter.nextDocumentRecord());
        }
        assertEquals(1000, docs.size());
    }

    @Test
    public void test_delete_by_prj() throws InterruptedException {

        loadSampleRecords(1000, "projecttestone");
        loadSampleRecords(20, "projecttestone-bis");

        long count = elasticsearchOperations.count(Query.findAll(), ElasticRecord.class);
        assertEquals(1020, count);

        service.deleteElasticRecordsByProject("projecttestone-bis");
        ElasticUtil.refreshIndex(elasticsearchOperations);
        count = elasticsearchOperations.count(Query.findAll(), ElasticRecord.class);
        assertEquals(1000, count);

        service.deleteElasticRecordsByProject("projecttestone");
        ElasticUtil.refreshIndex(elasticsearchOperations);
        count = elasticsearchOperations.count(Query.findAll(), ElasticRecord.class);
        assertEquals(0, count);
    }

    private void loadSampleRecords(int count, String project) {
        List<DocumentRecord> listP1 = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            DocumentRecord d = new DocumentRecord((long) i, project, "controlNum", new ArrayList<Datafield>(), "searchfield");
            listP1.add(d);
        }
        service.saveDocumentRecords(listP1, project);
    }


}
