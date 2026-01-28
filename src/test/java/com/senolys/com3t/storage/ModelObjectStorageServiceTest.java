package com.senolys.com3t.storage;


import com.senolys.com3t.container.AbstractContainerBaseTest;
import com.senolys.com3t.migration.model.out.MigrationEntity;
import com.senolys.com3t.migration.model.out.ModelObject;
import com.senolys.com3t.service.ModelObjectStorageService;
import com.senolys.com3t.util.ElasticUtil;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.elasticsearch.core.ElasticsearchOperations;
import org.springframework.data.elasticsearch.core.query.Query;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class ModelObjectStorageServiceTest extends AbstractContainerBaseTest {

    @Value("${com3t.elastic.chunk.size}")
    private int PAGE_SIZE;

    @Autowired
    private ElasticsearchOperations elasticsearchOperations;

    @Autowired
    private ModelObjectStorageService service;

//	@Autowired
//	private ModelObjectRepository repository;

    @BeforeEach
    public void beforeEach() {
        ElasticUtil.initMapping(elasticsearchOperations);
        elasticsearchOperations.delete(Query.findAll(), ModelObject.class);
    }

    @AfterEach
    public void afterEach() {
        elasticsearchOperations.delete(Query.findAll(), ModelObject.class);
    }

    @Test
    @Disabled
    public void test_delete_all() {
        List<MigrationEntity> listP1 = new ArrayList<>();
        for (int i = 0; i < 4; i++) {
            MigrationEntity m = new MigrationEntity();
            m.setProject("projecttestone");
            m.setType("WORK");
            m.setIdentifier("OUlala");
            listP1.add(m);
        }
        service.saveMigrationObjects(listP1, "projecttestone");
        long count = elasticsearchOperations.count(Query.findAll(), ModelObject.class);
        assertEquals(4, count);

        elasticsearchOperations.delete(Query.findAll(), ModelObject.class);
        ElasticUtil.refreshIndex(elasticsearchOperations);

        count = elasticsearchOperations.count(Query.findAll(), ModelObject.class);
        assertEquals(0, count);
    }

    @Test
    @Disabled
    public void test_delete_by_prj() {
        List<MigrationEntity> listP1 = new ArrayList<>();
        for (int i = 0; i < 4; i++) {
            MigrationEntity m = new MigrationEntity();
            m.setProject("projecttestone");
            m.setType("WORK");
            m.setIdentifier("OUlala");
            listP1.add(m);
        }
        service.saveMigrationObjects(listP1, "projecttestone");

        List<MigrationEntity> listP2 = new ArrayList<>();
        for (int i = 0; i < 1000; i++) {
            MigrationEntity m = new MigrationEntity();
            m.setProject("project-testone");
            m.setType("WORK");
            m.setIdentifier("OUlala");
            listP2.add(m);
        }
        service.saveMigrationObjects(listP2, "project-testone");

        long count = elasticsearchOperations.count(Query.findAll(), ModelObject.class);
        assertEquals(1004, count);

        service.deleteByProjectId("project-testone");
        count = elasticsearchOperations.count(Query.findAll(), ModelObject.class);
        assertEquals(4, count);

        service.deleteByProjectId("projecttestone");
        count = elasticsearchOperations.count(Query.findAll(), ModelObject.class);
        assertEquals(0, count);
    }

}
