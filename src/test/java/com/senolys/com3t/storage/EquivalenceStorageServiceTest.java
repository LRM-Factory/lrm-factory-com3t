package com.senolys.com3t.storage;

import com.senolys.com3t.container.AbstractContainerBaseTest;
import com.senolys.com3t.model.enums.EntityType;
import com.senolys.com3t.service.EquivalenceStorageService;
import com.senolys.com3t.storage.elastic.ElasticEquivalence;
import com.senolys.com3t.util.ElasticUtil;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.data.elasticsearch.client.elc.NativeQuery;
import org.springframework.data.elasticsearch.core.ElasticsearchOperations;
import org.springframework.data.elasticsearch.core.mapping.IndexCoordinates;
import org.springframework.data.elasticsearch.core.query.Query;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class EquivalenceStorageServiceTest extends AbstractContainerBaseTest {

	@Value("${com3t.elastic.chunk.size}")
	private int PAGE_SIZE;

	@Autowired
	private ElasticsearchOperations elasticsearchOperations;

	@Autowired
	private EquivalenceStorageService service;

//	@Autowired
//	private ElasticEquivalenceRepository repository;

	@BeforeEach
	public void beforeEach() {
		ElasticUtil.initMapping(elasticsearchOperations);
//		repository.deleteAll();
		deleteAllEquivalences();
		//elasticsearchOperations.delete(Query.findAll(), ElasticEquivalence.class);
	}
	private void deleteAllEquivalences() {
		int maxRetries = 3;
		for (int attempt = 0; attempt < maxRetries; attempt++) {
			try {
				NativeQuery query = NativeQuery.builder()
						.withQuery(Query.findAll())
						.build();

				elasticsearchOperations.delete(query, ElasticEquivalence.class, IndexCoordinates.of("equivalence_index"));
				return; // Si la suppression réussit, sortez de la méthode
			} catch (OptimisticLockingFailureException e) {
				if (attempt == maxRetries - 1) {
					throw e; // Relancez l'exception si toutes les tentatives ont échoué
				}
				// Attendez un peu avant de réessayer
				try {
					Thread.sleep(100);
				} catch (InterruptedException ie) {
					Thread.currentThread().interrupt();
					throw new RuntimeException(ie);
				}
			}
		}
	}
	@AfterEach
	public void afterEach() {
//		repository.deleteAll();
		elasticsearchOperations.delete(Query.findAll(), ElasticEquivalence.class);
	}

	@Test
	public void test_save_equivalences() {
		List<ElasticEquivalence> listP1 = new ArrayList<>();
		for (int i = 0; i < PAGE_SIZE + 1000; i++) {
			listP1.add(new ElasticEquivalence("projecttestone", "projecttestone-" + i, "uniqueId", "WORK"));
		}
		service.saveEquivalences(listP1);

		long count = elasticsearchOperations.count(Query.findAll(), ElasticEquivalence.class);
		assertEquals(PAGE_SIZE + 1000, count);
	}

	@Test
	@Disabled
	public void test_get_equivalences() {
		// Add p1
		List<ElasticEquivalence> listP1 = new ArrayList<>();
		for (int i = 0; i < PAGE_SIZE + 1000; i++) {
			listP1.add(new ElasticEquivalence("projecttestone", "projecttestone-" + i, "uniqueId", "WORK"));
		}
		service.saveEquivalences(listP1);

		// Add project-testone
		List<ElasticEquivalence> listP_1 = new ArrayList<>();
		for (int i = 0; i < PAGE_SIZE + 4000; i++) {
			listP_1.add(new ElasticEquivalence("project-testone", "project-testone-" + i, "uniqueId", "WORK"));
		}
		service.saveEquivalences(listP_1);

		long count = elasticsearchOperations.count(Query.findAll(), ElasticEquivalence.class);
		assertEquals(11000 + 14000, count);

		ElasticUtil.refreshIndex(elasticsearchOperations);
		Map<String, String> ret = service.getEquivalenceMap("project-testone");
		assertEquals(PAGE_SIZE + 4000, ret.size());
	}

	@Test
	@Disabled
	public void test_delete_all_equivalences() {
		List<ElasticEquivalence> listP1 = new ArrayList<>();
		for (int i = 0; i < 4; i++) {
			listP1.add(new ElasticEquivalence("projecttestone", "projecttestone-" + i, "uniqueId", "WORK"));
		}
		service.saveEquivalences(listP1);

		long count = elasticsearchOperations.count(Query.findAll(), ElasticEquivalence.class);
		assertEquals(4, count);

		service.deleteAllEquivalences();
		
		ElasticUtil.refreshIndex(elasticsearchOperations);
		count = elasticsearchOperations.count(Query.findAll(), ElasticEquivalence.class);
		assertEquals(0, count);
	}


	@Test
	@Disabled
	public void test_delete_all_equivalences_by_prj() {
		List<ElasticEquivalence> listP1 = new ArrayList<>();
		for (int i = 0; i < 4; i++) {
			listP1.add(new ElasticEquivalence("projecttestone", "projecttestone-" + i, "uniqueId", "WORK"));
		}
		service.saveEquivalences(listP1);

		List<ElasticEquivalence> listP2 = new ArrayList<>();
		for (int i = 0; i < 6; i++) {
			listP2.add(new ElasticEquivalence("project-testone", "project-testone-" + i, "uniqueId", "WORK"));
		}
		service.saveEquivalences(listP2);
		long count = elasticsearchOperations.count(Query.findAll(), ElasticEquivalence.class);
		assertEquals(10, count);

		service.deleteEquivalences("p3");
		count = elasticsearchOperations.count(Query.findAll(), ElasticEquivalence.class);
		assertEquals(10, count);

		service.deleteEquivalences("project-testone");
		count = elasticsearchOperations.count(Query.findAll(), ElasticEquivalence.class);
		assertEquals(4, count);

		service.deleteEquivalences("projecttestone");
		count = elasticsearchOperations.count(Query.findAll(), ElasticEquivalence.class);
		assertEquals(0, count);
	}

	@Test
	@Disabled
	public void test_delete_all_equivalences_by_prj_and_type() {
		List<ElasticEquivalence> listP1 = new ArrayList<>();
		for (int i = 0; i < 4; i++) {
			listP1.add(new ElasticEquivalence("projecttestone", "projecttestone-a" + i, "uniqueId", EntityType.WORK.name()));
		}
		for (int i = 0; i < 4; i++) {
			listP1.add(new ElasticEquivalence("projecttestone", "projecttestone-b" + i, "uniqueId", EntityType.AGENT.name()));
		}
		service.saveEquivalences(listP1);

		List<ElasticEquivalence> listP2 = new ArrayList<>();
		for (int i = 0; i < 6; i++) {
			listP2.add(new ElasticEquivalence("project-testone", "project-testone-a" + i, "uniqueId", EntityType.WORK.name()));
		}
		for (int i = 0; i < 6; i++) {
			listP2.add(new ElasticEquivalence("project-testone", "project-testone-b" + i, "uniqueId", EntityType.AGENT.name()));
		}
		service.saveEquivalences(listP2);

		long count = elasticsearchOperations.count(Query.findAll(), ElasticEquivalence.class);
		assertEquals(20, count);

		service.deleteEquivalences("projecttestone", EntityType.PLACE);
		count = elasticsearchOperations.count(Query.findAll(), ElasticEquivalence.class);
		assertEquals(20, count);

		service.deleteEquivalences("projecttestone", EntityType.AGENT);
		count = elasticsearchOperations.count(Query.findAll(), ElasticEquivalence.class);
		assertEquals(16, count);

		service.deleteEquivalences("project-testone", EntityType.AGENT);
		count = elasticsearchOperations.count(Query.findAll(), ElasticEquivalence.class);
		assertEquals(10, count);
	}
}
