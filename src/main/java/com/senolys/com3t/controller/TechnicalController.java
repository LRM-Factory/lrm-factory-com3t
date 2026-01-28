package com.senolys.com3t.controller;


import com.fasterxml.jackson.core.JsonProcessingException;
import com.senolys.com3t.model.dto.Outcoming;
import com.senolys.com3t.service.EntityStorageService;
import com.senolys.com3t.service.EquivalenceStorageService;
import com.senolys.com3t.service.ModelObjectStorageService;
import com.senolys.com3t.service.RecordStorageService;
import com.senolys.com3t.storage.elastic.ElasticEntity;
import com.senolys.com3t.storage.elastic.ElasticEquivalence;
import com.senolys.com3t.storage.elastic.ElasticRecord;
import io.swagger.v3.oas.annotations.Hidden;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.elasticsearch.core.ElasticsearchOperations;
import org.springframework.data.elasticsearch.core.document.Document;
import org.springframework.web.bind.annotation.*;

@Hidden
@RestController
@RequestMapping("/technical")
public class TechnicalController {

	@Value("${com3t.security.technical.code}")
	private String secureCode;

	@Autowired
	private ElasticsearchOperations operations;

	@Autowired
	private EntityStorageService entityStorageService;

	@Autowired
	private RecordStorageService recordStorageService;

	@Autowired
	private EquivalenceStorageService equivalenceStorageService;

	@Autowired
	private ModelObjectStorageService modelObjectStorageService;

//	@Autowired
//	private TestMediumDocumentService mediumDocumentService;

	@PostMapping("/update-mappings")
	public String createInnerMappingOnProjectEntities(@RequestParam String code){
		Document doc;
		if(code.equals(secureCode)){
			doc = operations.indexOps(ElasticEquivalence.class).createMapping();
			operations.indexOps(ElasticEquivalence.class).putMapping(doc);

			doc = operations.indexOps(ElasticEntity.class).createMapping();
			operations.indexOps(ElasticEntity.class).putMapping(doc);

			doc = operations.indexOps(ElasticRecord.class).createMapping();
			operations.indexOps(ElasticRecord.class).putMapping(doc);

			// for some reason, I cannot update mappings of migration entities, but it works without having to do it,
			// so let's not worry about it :)
//			doc = operations.indexOps(ModelObject.class).createMapping();
//			operations.indexOps(ModelObject.class).putMapping(doc);

//			doc = operations.indexOps(TestMediumDocument.class).createMapping();
//			operations.indexOps(TestMediumDocument.class).putMapping(doc);
			return "YES";
		}
		return "NO";
	}

	@PutMapping("/es/elasticrecordindex/update-search-fields")
	public String createSearchFieldRecord(@RequestParam String code){
		if(code.equals(secureCode)){
			recordStorageService.updateSearchFieldToAll();
			return "PROCESS RUNNING";
		}
		return "NO";
	}

	@PutMapping("/es/packedobjectindex/update-search-fields")
	public String createSearchFieldPackedObject(@RequestParam String code){
		if(code.equals(secureCode)){
			modelObjectStorageService.updateSearchFields();
			return "PROCESS RUNNING";
		}
		return "NO";
	}

	@DeleteMapping("/es/elasticentityindex")
	public String deleteEntities(@RequestParam String code){
		if(code.equals(secureCode)){
			entityStorageService.deleteAllEntitiesRecords();
			return "YES";
		}
		return "NO";
	}

	@DeleteMapping("/es/elasticrecordindex")
	public String deleteRecords(@RequestParam String code){
		if(code.equals(secureCode)){
			recordStorageService.deleteAllElasticRecords();
			return "YES";
		}
		return "NO";
	}

	@DeleteMapping("/es/migration_object")
	public String deleteMigrationObjects(@RequestParam String code){
		if(code.equals(secureCode)){
			modelObjectStorageService.deleteAllMigrationObjects();
			return "YES";
		}
		return "NO";
	}

	@DeleteMapping("/es/equivalences")
	public String deleteEquivalences(@RequestParam String code, @RequestParam String projectId){
		if(code.equals(secureCode)){
			equivalenceStorageService.deleteAllEquivalences();
			return "YES";
		}
		return "NO";
	}

	@DeleteMapping("/es/equivalences/{projectId}")
	public String deleteEquivalencesByProject(@PathVariable("projectId") String projectId, @RequestParam String code){
		if(code.equals(secureCode)){
			equivalenceStorageService.deleteEquivalences(projectId);
			return "YES";
		}
		return "NO";
	}


	@GetMapping("/outcoming")
	private Outcoming getOutcomingFile() throws JsonProcessingException {
		return Outcoming.getDefault();
	}

//	@GetMapping("/test/init-medium")
//	public String initMediumVectorDB() {
//		mediumDocumentService.init();
//		return "OK";
//	}

//	@GetMapping("/test/search-medium")
//	public List<TestMediumDocument> searchMediumVectorDB(@RequestParam String term) {
//		return mediumDocumentService.search(term);
//	}

//	@PostMapping("/gen/entities/example")
//	private void createExampleEntities(@RequestParam String code){
//		String prj1 = "ProjetTest1";
//		String prj2 = "ProjetTest2";
//
//		ElasticEntity e1 = new ElasticEntity(prj1, "identifier1", "Machin");
//		ElasticEntity e2 = new ElasticEntity(prj1, "identifier2", "Truc");
//		ElasticEntity e3 = new ElasticEntity(prj1, "identifier3", "Bidule");
//		e1.getProjects().add(new Property(Project.URI, prj2));
//		e2.getProjects().add(new Property(Project.URI, prj2));
//		e3.getProjects().add(new Property(Project.URI, prj2));
//
//		List<ElasticEntity> list = List.of(
//				new ElasticEntity(prj1, "identifier1", "Machin"),
//				new ElasticEntity(prj1, "identifier2", "Truc"),
//				new ElasticEntity(prj1, "identifier3", "Bidule"),
//				new ElasticEntity(prj2, "identifier1", "Machin"),
//				new ElasticEntity(prj2, "identifier2", "Truc"),
//				new ElasticEntity(prj2, "identifier3", "Bidule"),
//				e1, e2, e3
//		);
//
//		list.forEach(it -> entityStorageService.createElasticRecordIndex(it));
//	}

}


