package com.senolys.com3t;

import com.fasterxml.jackson.core.JsonFactory;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.senolys.com3t.container.AbstractContainerBaseTest;
import com.senolys.com3t.deduplication.Deduplication;
import com.senolys.com3t.deduplication.dataset.ACMDBLPDataset;
import com.senolys.com3t.deduplication.model.Pair;
import com.senolys.com3t.functional.ProjectManagement;
import com.senolys.com3t.input.RecordCatalog;
import com.senolys.com3t.input.analysis.model.DocumentRecord;
import com.senolys.com3t.input.analysis.model.RecordBuffer;
import com.senolys.com3t.input.format.Metadata;
import com.senolys.com3t.input.format.MetadataRepository;
import com.senolys.com3t.input.specific.SpecificMetadataImpl;
import com.senolys.com3t.input.util.MARCUtils;
import com.senolys.com3t.migration.Migration;
import com.senolys.com3t.migration.ModelRepository;
import com.senolys.com3t.migration.model.Project;
import com.senolys.com3t.migration.model.Version;
import com.senolys.com3t.migration.model.out.MockMigrationModel;
import com.senolys.com3t.migration.model.v4.ModelVersionV4;
import com.senolys.com3t.migration.process.MigrationProcess;
import com.senolys.com3t.migration.rdf.RDFGenerator;
import com.senolys.com3t.migration.rdf.RDFUtils;
import com.senolys.com3t.migration.service.Database;
import com.senolys.com3t.model.dto.MetadataDTO;
import com.senolys.com3t.model.dto.Outcoming;
import com.senolys.com3t.service.EntityStorageService;
import com.senolys.com3t.service.RecordStorageService;
import com.senolys.com3t.storage.elastic.ElasticEntity;
import com.senolys.com3t.storage.elastic.ElasticSubfield;
import com.senolys.com3t.storage.s3.S3StorageService;
import com.senolys.com3t.util.ElasticUtil;
import io.minio.errors.ErrorResponseException;
import io.minio.errors.InsufficientDataException;
import io.minio.errors.InternalException;
import io.minio.errors.InvalidResponseException;
import io.minio.errors.ServerException;
import io.minio.errors.XmlParserException;
import org.apache.jena.rdf.model.Model;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.marc4j.MarcPermissiveStreamReader;
import org.marc4j.MarcReader;
import org.marc4j.marc.DataField;
import org.marc4j.marc.Record;
import org.marc4j.marc.Subfield;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.data.elasticsearch.core.ElasticsearchOperations;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class Com3tApplicationTests extends AbstractContainerBaseTest {

    @Autowired
    private RecordStorageService recordStorageService;

    @Autowired
    private EntityStorageService entityStorageService;

    @Autowired
    private S3StorageService s3StorageService;

    @Autowired
    private ElasticsearchOperations elasticsearchOperations;

    public static final String DUMMY_DOCUMENT_TITLE = "Dr Jekyll and Mr Hyde";

    public static final String DUMMY_DOCUMENT_AUTHOR = "Robert Louis Stevenson";

    private static final String DUMMY_RECORD_NUMBER = "123-456-789";

    private static final String DUMMY_PROJECT_NUMBER = "project-123456";

    private static final Integer NUMBER_OF_RECORD_TESTED = 50;

    private static final Logger logger = LoggerFactory.getLogger(Com3tApplicationTests.class);

    @BeforeEach
    void cleanUp() {
        ElasticUtil.initMapping(elasticsearchOperations);
        // Delete MetadataRepositoryFileds.json and MigrationExport.xml_1.xml files
        String[] fileNames = {"MetadataRepositoryFields.json", "MigrationExport.xml_1.xml"};
        PathMatchingResourcePatternResolver resolver = new PathMatchingResourcePatternResolver();
        try {
            Resource[] resources = resolver.getResources("./*");
            for (Resource resource : resources) {
                for (String fileName : fileNames) {
                    if (resource.getFile().getName().equals(fileName)) {
                        logger.info("Deleting file: {}", fileName);
                        resource.getFile().delete();
                    }
                }
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

    }

    /**
     * Test to check the elasticsearch database connection and to initialize indexes
     */
    @Test
    @Order(1)
    void checkDatabase() throws InterruptedException {

        // Check for records
        DocumentRecord.Builder builder = new DocumentRecord.Builder();
        builder.setId(new Random().nextLong());
        builder.setControlNumber(DUMMY_RECORD_NUMBER);
        builder.addField("200", new com.senolys.com3t.input.analysis.model.Subfield("a", DUMMY_DOCUMENT_TITLE));
        recordStorageService.saveDocumentRecord(builder.build(), "testproject");
        Thread.sleep(1000);
        recordStorageService.deleteAllElasticRecords();
        Thread.sleep(1000);

        // Check for entities
        ElasticEntity entity = new ElasticEntity();
        entity.setId(String.valueOf(new Random().nextLong()));
        entity.setIdentifier(String.valueOf(new Random().nextLong()));
        entity.setTitle(DUMMY_DOCUMENT_TITLE);
        entityStorageService.createElasticRecordIndex(entity);
        Thread.sleep(1000);
        entityStorageService.deleteAllEntitiesRecords();
        Thread.sleep(1000);

        logger.info("[COMET - Test1] - Database check ok");
    }

    /**
     * Test to check elasticsearch repository
     */
    @Test
    @Order(2)
    @Disabled
    void testSearchInElasticRecords() throws InterruptedException {

        DocumentRecord.Builder builder = new DocumentRecord.Builder();
        builder.setId(new Random().nextLong());
        builder.setControlNumber(DUMMY_RECORD_NUMBER);
        builder.addField("200", new com.senolys.com3t.input.analysis.model.Subfield("a", DUMMY_DOCUMENT_TITLE));
        recordStorageService.saveDocumentRecord(builder.build(), "testproject");
        Thread.sleep(1000);

        Map<String, String> goodQueryParams = new HashMap<String, String>();
        goodQueryParams.put("recordid", DUMMY_RECORD_NUMBER);
        goodQueryParams.put("title", DUMMY_DOCUMENT_TITLE);
        int goodSearchResultSize = recordStorageService.findRecordsByMultipleAttribute(goodQueryParams, true)
                .size();
        logger.info("[COMET - Test2] - Good ResultSize : " + goodSearchResultSize);
        assertTrue(goodSearchResultSize > 0);

        Map<String, String> wrongQueryParams = new HashMap<String, String>();
        wrongQueryParams.put("recordid", "579-xxx-aaa");
        wrongQueryParams.put("title", "wrong data");
        int wrongSearchResultSize = recordStorageService.findRecordsByMultipleAttribute(wrongQueryParams, true)
                .size();
        logger.info("[COMET - Test2] - Wrong ResultSize : " + wrongSearchResultSize);
        assertFalse(wrongSearchResultSize > 0);

        Map<String, String> goodQueryParams2 = new HashMap<String, String>();
        goodQueryParams2.put("recordid", DUMMY_RECORD_NUMBER);
        goodQueryParams2.put("title", DUMMY_DOCUMENT_TITLE);
        ElasticSubfield recordProperty = recordStorageService.findRecordsByMultipleAttribute(goodQueryParams2, true).get(0)
                .getDatafields().get(0).getSubfields().get(0);
        logger.info("[COMET - Test2] - Title property found : " + recordProperty);
        assertNotNull(recordProperty);
        assertEquals(recordProperty.getValue(), DUMMY_DOCUMENT_TITLE);

        recordStorageService.deleteAllElasticRecords();
        Thread.sleep(1000);
        logger.info("[COMET - Test2] - Database is cleared");

    }

    /**
     * Test the metadata analysis (loading metadata repository + analysis) on a
     * dummy record
     */
    @Test
    @Order(3)
    @Disabled
    void testLoadingADummyRecordCatalog() throws IOException, InterruptedException, InvalidKeyException,
            NoSuchAlgorithmException, ErrorResponseException, InsufficientDataException, InternalException,
            InvalidResponseException, ServerException, XmlParserException, IllegalArgumentException {

        RecordCatalog catalog = new RecordCatalog();
        catalog.setId(DUMMY_PROJECT_NUMBER);
        catalog.setMetadataRepository(new MetadataRepository());
        catalog.getMetadataRepository().setFields(new ArrayList<Metadata>());

        // Download the metadata repository (to read record)
        String metadataRepositoryPath = new ClassPathResource("MetadataRepositoryFields.json").getPath();

        s3StorageService.downloadFile("com3t", "MetadataRepositoryFields.json", metadataRepositoryPath);
        Thread.sleep(1000);
        logger.info("[COMET - Test3] - Metadata repository has been downloaded");

        String path = new ClassPathResource("MetadataRepositoryFields.json").getPath();
        File metadataRepository = new File(path);
        ObjectMapper objectMapper = new ObjectMapper();
        JsonParser parser = new JsonFactory().createParser(metadataRepository);
        List<MetadataDTO> myObjects = objectMapper.readValue(parser,
                objectMapper.getTypeFactory().constructCollectionType(List.class, MetadataDTO.class));
        logger.info("[COMET - Test3] - Metadata repository has been loaded in application");

        String savedMetadataNameForTesting = "";

        for (MetadataDTO object : myObjects) {
            catalog.getMetadataRepository().getFields()
                    .add(new Metadata(object.getMetagroup(), object.getValue(), object.getCode(), object.getMultiple()));
            if (object.getCode().equals("200$a")) {
                savedMetadataNameForTesting = object.getValue();
            }
        }

        DocumentRecord.Builder builder = new DocumentRecord.Builder();
        builder.setId(new Random().nextLong());
        builder.setControlNumber(DUMMY_RECORD_NUMBER);
        builder.addField("200", new com.senolys.com3t.input.analysis.model.Subfield("a", DUMMY_DOCUMENT_TITLE));

        RecordBuffer buffer = new RecordBuffer();
        buffer.setRecords(new ArrayList<DocumentRecord>());
        buffer.addRecord(builder.build());

        List<RecordBuffer> buffers = new ArrayList<RecordBuffer>();
        buffers.add(buffer);

        catalog.setBuffers(buffers);
        catalog.analyzeMetadata();

        assertTrue(catalog.getAnalysis().getKnownFields().contains(savedMetadataNameForTesting));

        parser.close();

        recordStorageService.deleteAllElasticRecords();
        Thread.sleep(3000);
        logger.info("[COMET - Test3] - Database is cleared");
    }

    /**
     * Test the (big) deduplication process on local classic evaluation data
     * ACM/DBLP
     */
    @Test
    @Order(4)
    void testDeduplicationACMDBLPDatasets() throws IOException {

        ACMDBLPDataset dataset = new ACMDBLPDataset();

        dataset.getMatchingAttrs().add("title");
        dataset.getMatchingAttrs().add("authors");

        dataset.getBlockingAttrs().add("title");
        dataset.getBlockingAttrs().add("authors");
        dataset.getBlockingAttrs().add("year");

        Deduplication dedup = new Deduplication(dataset);
        List<Pair> result = dedup.process(false);

        dataset.evaluate(result);

    }

    /**
     * Test loading a real UNIMARC catalog of records and to index
     * NUMBER_OF_RECORD_TESTED of those records records into elasticsearch
     */
    @Test
    @Order(5)
    void testLoadingARealUNIMARCDataset() throws IOException, InterruptedException, InvalidKeyException,
            NoSuchAlgorithmException, ErrorResponseException, InsufficientDataException, InternalException,
            InvalidResponseException, ServerException, XmlParserException, IllegalArgumentException {

        RecordBuffer buffer = new RecordBuffer();
        buffer.setRecords(new ArrayList<DocumentRecord>());

        String metadataRepositoryPath = new ClassPathResource("sample.raw").getPath();
        s3StorageService.downloadFile("com3t", "sample.raw", metadataRepositoryPath);
        Thread.sleep(1000);
        logger.info("[COMET - Test5] - Catalog of records has been downloaded");

        String datasetPath = new ClassPathResource("sample.raw").getPath();
        MarcReader reader = null;

        final InputStream in = new FileInputStream(datasetPath);
        reader = new MarcPermissiveStreamReader(in, true, true);

        logger.info("[COMET - Test5] - UNIMARC Reader Catalog is ok");

        int count = 0;
        while (reader.hasNext() && count < NUMBER_OF_RECORD_TESTED) {

            final Record r = reader.next();

            DocumentRecord.Builder builder = new DocumentRecord.Builder();
            builder.setId(new Random().nextLong());
            builder.setControlNumber(r.getControlNumber());

            for (DataField d : r.getDataFields()) {
                for (Subfield s : d.getSubfields()) {
                    builder.addField(d.getTag(), new com.senolys.com3t.input.analysis.model.Subfield(String.valueOf(s.getCode()), s.getData()));
                }
            }

            buffer.addRecord(builder.build());
            count = count + 1;

        }

        recordStorageService.saveDocumentRecords(buffer.getRecords(), "testproject");
        Thread.sleep(3000);

        logger.info("[COMET - Test5] " + buffer.getRecords().size() + " records has been saved into database");

        in.close();
        File dataset = new File(datasetPath);
        if (dataset.exists() && dataset.delete()) {
            logger.info("[COMET - Test5] - Dataset file was removed");
        }

    }

    /**
     * Test the analysis of records already saved in elasticsearch
     *
     * @throws IOException
     * @throws InterruptedException
     */
    @Test
    @Order(6)
    void testAnalysingARealUNIMARCDataset() throws IOException, InterruptedException {

        List<RecordBuffer> buffers = new ArrayList<RecordBuffer>();
        RecordBuffer buffer = new RecordBuffer();
        buffer.setRecords(new ArrayList<DocumentRecord>());

        buffer.getRecords()
                .addAll(recordStorageService.extractDocumentRecordsFromSearchByOneAttribute("project", "testproject"));
        buffers.add(buffer);

        logger.info("[COMET - Test6] - Loaded " + buffer.getRecords().size() + " records from database");

        RecordCatalog catalog = new RecordCatalog();
        catalog.setId(DUMMY_PROJECT_NUMBER);
        catalog.setMetadataRepository(new MetadataRepository());
        catalog.getMetadataRepository().setFields(new ArrayList<Metadata>());

        PathMatchingResourcePatternResolver resolver = new PathMatchingResourcePatternResolver();
        Resource resource = resolver.getResource("/data/MetadataRepositoryFields.json");
        File metadataRepository = resource.getFile();
        ObjectMapper objectMapper = new ObjectMapper();
        JsonParser parser = new JsonFactory().createParser(metadataRepository);
        List<MetadataDTO> myObjects = objectMapper.readValue(parser,
                objectMapper.getTypeFactory().constructCollectionType(List.class, MetadataDTO.class));

        String savedMetadataNameForTesting = "";

        for (Object object : myObjects) {
            MetadataDTO m = (MetadataDTO) object;
            catalog.getMetadataRepository().getFields()
                    .add(new Metadata(m.getMetagroup(), m.getValue(), m.getCode(), m.getMultiple()));
            if (m.getCode().equals("200$a")) {
                savedMetadataNameForTesting = m.getValue();
            }
        }

        catalog.setBuffers(buffers);
        catalog.analyzeMetadata();

        assertEquals(NUMBER_OF_RECORD_TESTED, catalog.getAnalysis().getNumberOfRecords());
        assertTrue(catalog.getAnalysis().getKnownFields().contains(savedMetadataNameForTesting));

        parser.close();

    }

    @Test
    @Order(7)
    @Disabled
    void testMigratingRecords() throws IOException, InterruptedException, InvalidKeyException,
            NoSuchAlgorithmException, ErrorResponseException, InsufficientDataException, InternalException,
            InvalidResponseException, ServerException, XmlParserException, IllegalArgumentException {

        List<RecordBuffer> buffers = new ArrayList<RecordBuffer>();
        RecordBuffer buffer = new RecordBuffer();
        buffer.setRecords(new ArrayList<DocumentRecord>());

        buffer.getRecords()
                .addAll(recordStorageService.extractDocumentRecordsFromSearchByOneAttribute("project", "testproject"));
        buffers.add(buffer);

        RecordCatalog catalog = new RecordCatalog();
        catalog.setId(DUMMY_PROJECT_NUMBER);
        catalog.setMetadataRepository(new MetadataRepository());
        catalog.getMetadataRepository().setFields(new ArrayList<Metadata>());

        PathMatchingResourcePatternResolver resolver = new PathMatchingResourcePatternResolver();
        Resource resource = resolver.getResource("/data/MetadataRepositoryFields.json");
        File metadataRepository = resource.getFile();
        ObjectMapper objectMapper = new ObjectMapper();
        JsonParser parser = new JsonFactory().createParser(metadataRepository);
        List<MetadataDTO> myObjects = objectMapper.readValue(parser,
                objectMapper.getTypeFactory().constructCollectionType(List.class, MetadataDTO.class));

        for (Object object : myObjects) {
            MetadataDTO m = (MetadataDTO) object;
            catalog.getMetadataRepository().getFields()
                    .add(new Metadata(m.getMetagroup(), m.getValue(), m.getCode(), m.getMultiple()));
        }
        for (final Metadata meta : SpecificMetadataImpl.getExtendedMetadata()) {
            catalog.getMetadataRepository().getFields().add(meta);
        }

        catalog.setBuffers(buffers);

        // Prepare Migration

        ModelRepository system = new ModelRepository();
        Database database = new Database();

        final Version v = system.getVersion(ModelVersionV4.version);
        database.createDatabase(v.entities(), v.relationships());

        final ProjectManagement pm = new ProjectManagement(database);
        final Project project = new Project();
        project.initializeImport(catalog);
        project.setSave(true);
        project.setAutomated(false);
        project.setUtils(new MARCUtils());

        // Prepare the initial model
        // Download the metadata repository (to read record)
        String migrationModel = new ClassPathResource("ModelCases.json").getPath();
        s3StorageService.downloadFile("com3t", "ModelCases.json", migrationModel);
        logger.info("[COMET - Test7] - Migration model has been downloaded");

        MockMigrationModel mock = new MockMigrationModel(project, database);
        String modelPath = new ClassPathResource("ModelCases.json").getPath();
        File model = new File(modelPath);
        mock.createModel(model);

        pm.initializeProjectInDatabase(project);

        // Perform migration
        final MigrationProcess mp = new MigrationProcess(project, database, Outcoming.getDefault());
        Migration migration = mp.exec(project);

        entityStorageService.saveMigration(migration, Outcoming.getDefault());

        logger.info("[COMET - Test7] - Saved:  " + migration.getData().size() + " entities into database");

        Thread.sleep(5000);

        parser.close();
        if (metadataRepository.exists() && metadataRepository.delete()) {
            logger.info("[COMET - Test7] - Metadata Repository file was removed");
        }
        if (model.exists() && model.delete()) {
            logger.info("[COMET - Test7] - Model file was removed");
        }
    }

    @Test
    @Order(8)
    void testExtractRecords() throws InterruptedException {

        // Get the entities from database
        List<ElasticEntity> entities = entityStorageService.findAll();
        logger.info("[COMET - Test8] - Extract:  " + entities.size() + " from database");

        // Then extract it
        RDFGenerator rdfGenerator = new RDFGenerator();
        Model model = RDFUtils.initializeRDFModel(Outcoming.getDefault());
        rdfGenerator.generateRDFEntities(model, entities, null);
        String path = new ClassPathResource("target/test-classes/MigrationExport.xml").getPath();
        RDFUtils.writeRDFFile(model, path, 1);

        logger.info("[COMET - Test8] - XML export was written");

        Thread.sleep(1000);
        recordStorageService.deleteAllElasticRecords();
        Thread.sleep(1000);
        entityStorageService.deleteAllEntitiesRecords();
        Thread.sleep(2000);

        logger.info("[COMET - Test8] - Elasticdatabase was cleaned");

    }

}
