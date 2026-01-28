package com.senolys.com3t.service;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStream;
import java.io.Writer;
import java.nio.file.Files;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

import com.senolys.com3t.input.analysis.model.Analysis;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.apache.jena.rdf.model.Model;
import org.apache.jena.rdf.model.Property;
import org.apache.jena.rdf.model.Resource;
import org.apache.jena.rdf.model.ResourceFactory;
import org.apache.jena.vocabulary.RDF;
import org.marc4j.MarcPermissiveStreamReader;
import org.marc4j.MarcReader;
import org.marc4j.MarcXmlReader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.elasticsearch.core.ElasticsearchOperations;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.core.JsonFactory;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.senolys.com3t.functional.ProjectManagement;
import com.senolys.com3t.functional.RecordSetDataStat;
import com.senolys.com3t.input.RecordCatalog;
import com.senolys.com3t.input.analysis.core.Statistics;
import com.senolys.com3t.input.analysis.core.StatisticsVocabulary;
import com.senolys.com3t.input.analysis.model.DocumentRecord;
import com.senolys.com3t.input.analysis.model.RecordBuffer;
import com.senolys.com3t.input.format.Metadata;
import com.senolys.com3t.input.format.MetadataRepository;
import com.senolys.com3t.input.specific.SpecificMetadataImpl;
import com.senolys.com3t.input.util.MARCUtils;
import com.senolys.com3t.migration.Migration;
import com.senolys.com3t.migration.ModelRepository;
import com.senolys.com3t.migration.model.Mapping;
import com.senolys.com3t.migration.model.ModelCase;
import com.senolys.com3t.migration.model.Project;
import com.senolys.com3t.migration.model.Version;
import com.senolys.com3t.migration.model.out.MigrationEntity;
import com.senolys.com3t.migration.model.out.MockMigrationModel;
import com.senolys.com3t.migration.model.v4.ModelVersionV4;
import com.senolys.com3t.migration.process.MigrationProcess;
import com.senolys.com3t.migration.rdf.RDFGenerator;
import com.senolys.com3t.migration.rdf.RDFUtils;
import com.senolys.com3t.migration.service.Database;
import com.senolys.com3t.model.Job;
import com.senolys.com3t.model.dto.BatchStatistics;
import com.senolys.com3t.model.dto.DataLoadedDTO;
import com.senolys.com3t.model.dto.ExampleDTO;
import com.senolys.com3t.model.dto.MigrationStatistics;
import com.senolys.com3t.model.dto.Outcoming;
import com.senolys.com3t.model.dto.ProjectMessageDTO;
import com.senolys.com3t.model.dto.StatisticsDTO;
import com.senolys.com3t.model.dto.UnkownMetadataDTO;
import com.senolys.com3t.model.dto.UnkownMetadatasDTO;
import com.senolys.com3t.model.dto.UnmappedMetadataDTO;
import com.senolys.com3t.model.dto.UnmappedMetadatasDTO;
import com.senolys.com3t.model.enums.EntityType;
import com.senolys.com3t.service.util.DataLoaderToken;
import com.senolys.com3t.service.util.FilePathUtil;
import com.senolys.com3t.storage.elastic.ElasticEntity;
import com.senolys.com3t.storage.elastic.ElasticRecord;
import com.senolys.com3t.storage.s3.S3StorageService;

import io.minio.errors.ErrorResponseException;
import io.minio.errors.InsufficientDataException;
import io.minio.errors.InternalException;
import io.minio.errors.InvalidResponseException;
import io.minio.errors.ServerException;
import io.minio.errors.XmlParserException;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

@Service
public class Com3tService {

    @Value("${com3t.elastic.batch.size}")
    private int BATCH_SIZE;

    @Value("${com3t.sentence.embedding.modelpath}")
    private String sentenceEmbeddingModel;

    @Autowired
    private S3StorageService s3StorageService;

    @Autowired
    private RecordStorageService recordStorageService;

    @Autowired
    private RecordStatisticService recordStatisticService;

    @Autowired
    private ElasticsearchOperations elasticsearchOperations;

    @Autowired
    private EntityStorageService entityStorageService;

    @Autowired
    private ModelObjectStorageService modelObjectStorageService;

    @Autowired
    private EquivalenceStorageService equivalenceStorageService;

    @Autowired
    private JobStatusService jobStatusService;

    @Autowired
    private DeduplicationService deduplicationService;

    private static final Logger logger = LoggerFactory.getLogger(Com3tService.class);

    /**
     * Asynchronously load MARC raw file from a bucket into elastic search
     *
     * @param projectId  projectId
     * @param sources    sources
     * @param webhookUrl webhookUrl
     * @param version    api version
     */
    @Async
    public void loadDataAsync(
            @NotNull(message = "The projectId should not be null.") String projectId,
            @NotEmpty(message = "The sources should not be empty.") List<String> sources,
            @NotNull(message = "The Webhook URL should not be null.") String webhookUrl,
            ApiVersion version) throws ServerException, InsufficientDataException, ErrorResponseException, IOException,
            NoSuchAlgorithmException,
            InvalidKeyException, InvalidResponseException, XmlParserException, InternalException {
        long startTime = System.currentTimeMillis();
        Long id = jobStatusService.newJob(projectId, Job.LOAD_RECORDS);
        try {
            int recordsCount = loadData(projectId, sources, webhookUrl);

            DataLoaderToken.getInstance().releaseToken();
            jobStatusService.completeJob(id, "Records were successfully loaded");
            CallbackHandler.sendSuccess(version, new DataLoadedDTO(projectId, recordsCount), webhookUrl, startTime);
            logger.info("loading is done");

        } catch (Exception e) {
            DataLoaderToken.getInstance().releaseToken();

            CallbackHandler.sendError("/project/records/load-file", version, e, webhookUrl, startTime);
            jobStatusService.failJob(id, "Error while loading records", ExceptionUtils.getMessage(e));
            logger.info("loading failed");
            throw e;
        }
    }

    /**
     * Load MARC raw file from a bucket into elastic search
     * Optionally sends a notification to URL on completion
     *
     * @param projectId  projectId
     * @param sources    sources
     * @param webhookUrl webhookUrl
     * @throws ServerException           an exception
     * @throws InsufficientDataException an exception
     * @throws ErrorResponseException    an exception
     * @throws IOException               an exception
     * @throws NoSuchAlgorithmException  an exception
     * @throws InvalidKeyException       an exception
     * @throws InvalidResponseException  an exception
     * @throws XmlParserException        an exception
     * @throws InternalException         an exception
     * @throws InterruptedException      an exception
     */
    private int loadData(
            @NotNull(message = "The projectId should not be null.") String projectId,
            @NotEmpty(message = "The sources should not be empty.") List<String> sources,
            @NotNull(message = "The Webhook URL should not be null.") String webhookUrl) throws IOException,
            ServerException, InsufficientDataException, ErrorResponseException, NoSuchAlgorithmException,
            InvalidKeyException, InvalidResponseException, XmlParserException, InternalException {
        // delete data of project if exists
        recordStorageService.deleteElasticRecordsByProject(projectId);

        int recordsCount = 0;
        List<String> failedSources = new ArrayList<>();
        for (String source : sources) {
            RecordBuffer buffer = new RecordBuffer();
            buffer.setRecords(new ArrayList<>());

            logger.info("[COM3T] - Building records from {}", source);
            String localFileName = FilePathUtil.getLocalTempFilename(projectId, source);
            File localRawFile = null;
            InputStream in = null;
            try {
                ClassPathResource localClassPath = s3StorageService.downloadAndReplaceTempFile(projectId, source,
                        localFileName);
                String fileExtension = FilePathUtil.getFileExtension(localFileName);

                // read .raw or .xml file to MARC
                localRawFile = new File(localClassPath.getPath());
                in = new FileInputStream(localRawFile);
                MarcReader reader = null;
                if (FilePathUtil.isXmlFile(fileExtension)) {
                    reader = new MarcXmlReader(in);
                } else if (FilePathUtil.isRawFile(fileExtension)) {
                    reader = new MarcPermissiveStreamReader(in, true, true);
                } else {
                    logger.error("[COM3T] ERROR - Wrong format of source");
                    failedSources.add(source);
                }

                if (reader != null && reader.hasNext()) {
                    // From MARC, create Records
                    logger.info("[COM3T] - Processing records by batch of {}", BATCH_SIZE);
                    int batchCount = 0;

                    do {
                        buffer.addRecord(DocumentRecord.from(reader.next(), projectId));

                        // Index in elastic search
                        int currentBatchSize = buffer.getRecords().size();
                        if (currentBatchSize >= BATCH_SIZE) {
                            recordStorageService.saveDocumentRecords(buffer.getRecords(), projectId);
                            recordsCount += currentBatchSize;
                            batchCount++;
                            buffer.getRecords().clear();
                            logger.info("[COM3T] - Indexed batch {} with {} records from source {}", batchCount, currentBatchSize, source);
                        }
                    } while(reader.hasNext());

                    // Index remaining records if any
                    if (!buffer.getRecords().isEmpty()) {
                        recordStorageService.saveDocumentRecords(buffer.getRecords(), projectId);
                        recordsCount += buffer.getRecords().size();
                        batchCount++;
                        logger.info("[COM3T] - Indexed final batch {} with {} records from source {}",
                                batchCount, buffer.getRecords().size(), source);
                        buffer.getRecords().clear();
                    }
                    logger.info("[COM3T] - Indexed {} records from source {}", recordsCount, source);
                }
            } finally {
                // Close input stream if it was opened
                if (in != null) {
                    try {
                        in.close();
                    } catch (IOException e) {
                        logger.warn("[COM3T] - Failed to close input stream: {}", e.getMessage());
                    }
                }
                // Try to delete the file even an exception is raised
                if (localRawFile != null) {
                    try {
                        Files.deleteIfExists(localRawFile.toPath());
                        logger.info("[COM3T] - local .raw file was removed");
                    } catch (IOException e) {
                        logger.warn("[COM3T] - Failed to delete local file: {}", e.getMessage());
                    }
                }
            }
        }
        if (!failedSources.isEmpty()) {
            logger.warn("[COM3T] - Failed to process {} sources: {}", failedSources.size(), failedSources);
        }

        logger.info("[COM3T] - Dataset was loaded with {} records", recordsCount);
        return recordsCount;
    }

    /**
     * Asynchronously create a migration of this project. Will deposit the newly
     * created migration in the MinIO bucket
     * of the sources.
     *
     * @param projectId  projectId
     * @param webhookUrl webhookUrl
     * @param incoming   incoming
     * @param rules      rules
     * @param outcoming  outcoming
     * @param version    api version
     */
    @Async
    public void migrateAsync(@NotNull(message = "The projectId should not be null.") String projectId,
                             @NotNull(message = "The Webhook URL should not be null.") String webhookUrl,
                             @NotNull(message = "The incoming metadata relative file path should not be null.") String incoming,
                             @NotNull(message = "The rules relative file path should not be null.") String rules,
                             @NotNull(message = "The outcoming relative file path should not be null") String outcoming,
                             ApiVersion version) throws Exception {
        long startTime = System.currentTimeMillis();
        long id = jobStatusService.newJob(projectId, Job.MIGRATION);

        try {
            modelObjectStorageService.deleteByProjectId(projectId);
            StatisticsDTO dto = migrate(projectId, webhookUrl, incoming, rules, outcoming);
            jobStatusService.completeJob(id, "Migration successfully completed");
            CallbackHandler.sendSuccess(version, dto, webhookUrl, startTime);
            logger.info("Migration successfully completed");
            // exportAsync(projectId, webhookUrl, outcoming, version);
        } catch (Exception e) {
            CallbackHandler.sendError("/project/migration/create", version, e, webhookUrl, startTime);
            jobStatusService.failJob(id, "Migration failed", ExceptionUtils.getMessage(e));
            logger.info("Migration failed");
            throw e;
        }
    }

    /**
     * @param projectId  projectId
     * @param webhookUrl webhookUrl
     * @param incoming   incoming
     * @param rules      rules
     * @param outcoming  outcoming
     * @return
     * @throws Exception an exception
     */
    public StatisticsDTO migrate(
            @NotNull(message = "The projectId should not be null.") String projectId,
            @NotNull(message = "The Webhook URL should not be null.") String webhookUrl,
            @NotNull(message = "The incoming metadata relative file path should not be null.") String incoming,
            @NotNull(message = "The rules relative file path should not be null.") String rules,
            @NotNull(message = "The outcoming relative file path should not be null") String outcoming)
            throws Exception {
        // delete entities of project if exists
        modelObjectStorageService.deleteByProjectId(projectId);

        // delete pre-existing equivalences as ids will change
        equivalenceStorageService.deleteEquivalences(projectId);

        // get Metadata
        List<Metadata> metadata = getMetadataFields(projectId, incoming);
        // get Ontologies
        Outcoming ontologies = getOutcomingOntologies(projectId, outcoming);

        // These next 20 lines are only for stats
        // create catalog
        RecordCatalog catalog = new RecordCatalog();
        catalog.setId(projectId);
        catalog.setBuffers(List.of(new RecordBuffer()));
        catalog.setMetadataRepository(new MetadataRepository(metadata));
        // Create project
        final Project project = new Project();
        project.initializeImport(catalog);
        project.setSave(true);
        project.setAutomated(false);
        project.setUtils(new MARCUtils());
        ModelRepository system = new ModelRepository();
        Database database = new Database();
        final Version v = system.getVersion(ModelVersionV4.version);
        // get ModelCases
        MockMigrationModel migrationModel = getMigrationCases(project, database, v, projectId, rules);

        MigrationStatistics.Builder stats = new MigrationStatistics.Builder(
                projectId, recordStorageService.countByProject(projectId), metadata,
                migrationModel.getCases(), BATCH_SIZE);
        StatisticsDTO dto = null;
        List<DocumentRecord> records = new ArrayList<>();
        try (RecordStorageService.PitIterator iterator = recordStorageService.iteratorByProject(projectId)) {
            if (!iterator.hasNext()) {
                // verify that data exists in storage
                throw new Exception("Cannot migrate because no notices are available");
            }

            // Migrate in batches
            logger.info("Start batch migration");
            int count = 1;
            do {
                logger.info("Batch {} started", count++);
                // CREATE A BATCH of size
                while (iterator.hasNext() && records.size() < BATCH_SIZE) {
                    records.addAll(iterator.nextDocumentRecord());
                }
                logger.info("Set of {} records to migrate", records.size());
                BatchStatistics batchStats = migrateBatchOfRecords(projectId, records, metadata, rules, ontologies);
                logger.info("Batch migration completed with {} records migrated", batchStats.getRecords_count());
                stats.addBatchStatistics(batchStats);
                logger.info("Clear batch records");
                records.clear();
            } while (iterator.hasNext());

            logger.info("Batch Migration completed, generate statistics...");
            MigrationStatistics statistics = stats.build();
            logger.info("Migration statistics done");

            dto = saveMigrationStatisticsinS3(projectId, statistics);
            logger.info("Save migration statistics in S3: done");
        } finally {
            records.clear();
        }
        logger.info("[COMET] - Migration has completed");
        return dto;
    }

    private StatisticsDTO saveMigrationStatisticsinS3(String projectId, MigrationStatistics statistics)
            throws ServerException,
            InsufficientDataException, ErrorResponseException, IOException, NoSuchAlgorithmException,
            InvalidKeyException, InvalidResponseException, XmlParserException, InternalException {
        StatisticsDTO dto = statistics.toDTO();

        // save stats in bucket
        s3StorageService.saveAsJsonFile(projectId, dto, "migration_statistics.json");

        Date d = new Date();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy_MMM_dd_HH'h'mm", Locale.ENGLISH);
        String formattedDate = sdf.format(d);

        // save a duplicate of stats in bucket
        s3StorageService.saveAsJsonFile(projectId, dto, "migration_statistics_" + formattedDate + ".json");

        // save examples in bucket
        List<ExampleDTO> examples = statistics.getExamplesDTO();
        String filename = "migrated_examples_" + formattedDate + ".json";
        s3StorageService.saveAsJsonFile(projectId, examples, filename);

        return dto;
    }

    private BatchStatistics migrateBatchOfRecords(@NotNull String projectId,
                                                  List<DocumentRecord> records,
                                                  List<Metadata> metadatas,
                                                  String rules,
                                                  Outcoming ontologies) throws IOException, ServerException, InsufficientDataException,
            ErrorResponseException, NoSuchAlgorithmException,
            InvalidKeyException, InvalidResponseException, XmlParserException, InternalException, InterruptedException {
        logger.info("[COM3T] - Migrate batch of records (count=" + records.size() + ")");

        // create catalog
        RecordCatalog catalog = new RecordCatalog();
        catalog.setId(projectId);
        catalog.setBuffers(List.of(new RecordBuffer(records)));
        catalog.setMetadataRepository(new MetadataRepository(metadatas));

        // Create project
        final Project project = new Project();
        project.initializeImport(catalog);
        project.setSave(true);
        project.setAutomated(false);
        project.setUtils(new MARCUtils());

        ModelRepository system = new ModelRepository();
        Database database = new Database();
        final Version v = system.getVersion(ModelVersionV4.version);

        // get ModelCases
        MockMigrationModel migrationModel = getMigrationCases(project, database, v, projectId, rules);

        // project Management
        final ProjectManagement pm = new ProjectManagement(database, ontologies);
        pm.initializeProjectInDatabase(project);

        // Perform migration
        final MigrationProcess mp = new MigrationProcess(project, database, ontologies);
        Migration migration = mp.exec(project);

        modelObjectStorageService.saveMigrationObjects(migration.getData(), projectId);
        logger.info("[COMET] - Saved:  " + migration.getData().size() + " migration_objects into database");

        return migration.getStats();
    }

    /**
     * Gets the metadata of a project and read it. Extract all metadata declared in
     * it;
     *
     * @param projectId projectId
     * @param incoming  incoming
     * @return a list of metadata
     * @throws ServerException           an exception
     * @throws InsufficientDataException an exception
     * @throws ErrorResponseException    an exception
     * @throws IOException               an exception
     * @throws NoSuchAlgorithmException  an exception
     * @throws InvalidKeyException       an exception
     * @throws InvalidResponseException  an exception
     * @throws XmlParserException        an exception
     * @throws InternalException         an exception
     */
    private List<Metadata> getMetadataFields(String projectId, String incoming) throws ServerException,
            InsufficientDataException, ErrorResponseException, IOException, NoSuchAlgorithmException,
            InvalidKeyException, InvalidResponseException, XmlParserException, InternalException {

        String localFileName = FilePathUtil.getLocalTempFilename(projectId, incoming);
        File metadataRepository = null;
        List<Metadata> metadataList = new ArrayList<>();
        try {
            ClassPathResource metadataClassPath = s3StorageService.downloadAndReplaceTempFile(projectId, incoming,
                    localFileName);
            metadataRepository = new File(metadataClassPath.getPath());


            ObjectMapper objectMapper = new ObjectMapper();
            try (JsonParser parser = new JsonFactory().createParser(metadataRepository)) {
                metadataList = objectMapper.readValue(parser,
                        objectMapper.getTypeFactory().constructCollectionType(List.class, Metadata.class));

                metadataList.addAll(SpecificMetadataImpl.getExtendedMetadata());
            }
        } finally {
            if (metadataRepository != null) {
                try {
                    Files.deleteIfExists(metadataRepository.toPath());
                    logger.info("[COMET] - local metadata file was deleted");
                } catch (IOException e) {
                    logger.warn("[COMET] - Failed to delete local metadata: {}", e.getMessage());
                }
            }
        }

        return metadataList;
    }

    /**
     * Fetch the modelCases file from the MinIO bucket, then build the
     * MigrationModel from it
     *
     * @param database  database
     * @param version   version
     * @param projectId projectId
     * @return a migration model
     * @throws IOException               an exception
     * @throws ServerException           an exception
     * @throws InsufficientDataException an exception
     * @throws ErrorResponseException    an exception
     * @throws NoSuchAlgorithmException  an exception
     * @throws InvalidKeyException       an exception
     * @throws InvalidResponseException  an exception
     * @throws XmlParserException        an exception
     * @throws InternalException         an exception
     */
    private MockMigrationModel getMigrationCases(Project project, Database database, Version version, String projectId,
                                                 String rules) throws IOException, ServerException, InsufficientDataException, ErrorResponseException,
            NoSuchAlgorithmException, InvalidKeyException, InvalidResponseException, XmlParserException,
            InternalException {
        // Prepare Migration
        database.createDatabase(version.entities(), version.relationships());

        // Prepare the initial model
        // Download the metadata repository (to read record)
        File model = null;
        MockMigrationModel mock = null;
        String localFilename = FilePathUtil.getLocalTempFilename(projectId, rules);
        try {
            ClassPathResource modelClassPath = s3StorageService.downloadAndReplaceTempFile(projectId, rules, localFilename);
            model = new File(modelClassPath.getPath());

            mock = new MockMigrationModel(project, database);
            mock.createModel(model);
        } finally {
            if (model != null) {
                try {
                    Files.deleteIfExists(model.toPath());
                    logger.info("[COMET] - Model file was removed");
                } catch (IOException e) {
                    logger.warn("[COMET] - Failed to delete Model file: {}", e.getMessage());
                }
            }
        }
        return mock;
    }

    /**
     * Asynchronously run the analysis for this project
     *
     * @param projectId  projectId
     * @param webhookUrl webhookUrl
     * @param incoming   incoming
     * @param outcoming  outcoming
     * @param version
     */
    @Async
    public void analyzeAsync(
            @NotNull(message = "The projectId should not be null.") String projectId,
            @NotNull(message = "The Webhook URL should not be null.") String webhookUrl,
            @NotNull(message = "The incoming metadata relative file path should not be null.") String incoming,
            @NotNull(message = "The rules relative file path should not be null.") String rules,
            @NotNull(message = "The outcoming relative file path should not be null") String outcoming,
            ApiVersion version) {
        long startTime = System.currentTimeMillis();
        long id = jobStatusService.newJob(projectId, Job.ANALYSIS);
        try {
            Map<StatisticsVocabulary, List<Statistics>> payload = analyze(projectId, incoming, rules, outcoming);
            jobStatusService.completeJob(id, "Analysis successfully completed");
            CallbackHandler.sendSuccess(version, payload, webhookUrl, startTime);
            logger.info("Analysis completed");

        } catch (Exception | NoRecordsException e) {
            jobStatusService.failJob(id, "Analysis failed", ExceptionUtils.getMessage(e));
            CallbackHandler.sendError("/project/analysis", version, e, webhookUrl, startTime);
            logger.info("Analysis failed");
        }
    }

    /**
     * Run an analysis for a project. Send a notification to the specified URL on
     * completion. Uses batch processing to handle large datasets without memory issues.
     *
     * @param projectId projectId
     * @param incoming  incoming
     * @param outcoming outcoming
     * @return
     */
    private Map<StatisticsVocabulary, List<Statistics>> analyze(
            @NotNull(message = "The projectId should not be null.") String projectId,
            @NotNull(message = "The incoming metadata relative file path should not be null.") String incoming,
            @NotNull(message = "The rules relative file path should not be null.") String rules,
            @NotNull(message = "The outcoming relative file path should not be null") String outcoming)
            throws Exception, NoRecordsException {

        // verify that data exists in storage by checking count
        logger.info("Verify records exist for project: {}", projectId);
        long recordCount = recordStorageService.countByProject(projectId);
        logger.info("Found {} records", recordCount);

        // if no -> error
        if (recordCount == 0) {
            throw new NoRecordsException();
        }

        // get Metadata
        List<Metadata> metadata = getMetadataFields(projectId, incoming);
        logger.info("Load {} metadata", metadata.size());

        logger.info("Load ontologies");
        Outcoming ontologies;
        if (outcoming != null) {
            ontologies = getOutcomingOntologies(projectId, outcoming);
        } else {
            ontologies = Outcoming.getDefault();
        }
        logger.info("Load ontologies: {}", ontologies);

        // create catalog with empty buffer for project initialization
        RecordCatalog catalog = new RecordCatalog();
        catalog.setId(projectId);
        catalog.setBuffers(List.of(new RecordBuffer(new ArrayList<>())));
        catalog.setMetadataRepository(new MetadataRepository(metadata));

        // Create project
        final Project project = new Project();
        project.initializeImport(catalog);
        project.setSave(true);
        project.setAutomated(false);
        project.setUtils(new MARCUtils());

        ModelRepository system = new ModelRepository();
        Database database = new Database();
        final Version v = system.getVersion(ModelVersionV4.version);

        // get ModelCases
        MockMigrationModel migrationModel = getMigrationCases(project, database, v, projectId, rules);
        logger.info("Get migration cases: {}", migrationModel);

        // project Management
        final ProjectManagement pm = new ProjectManagement(database, ontologies);
        pm.initializeProjectInDatabase(project);

        // Use RecordStatisticService for batch processing statistics generation
        logger.info("Generate statistics using batch processing");
        Analysis analysis = recordStatisticService.computeStatistics(projectId, project, database);
        Map<StatisticsVocabulary, List<Statistics>> stats = recordStatisticService.generateStatistics(project, analysis);

        // Update project with pre-calculated statistics
        pm.generateStatistics(project, stats);
        logger.info("Statistics generation completed");

        // Build data composition using batch processing
        logger.info("Build data composition using batch processing");
        Map<String, RecordSetDataStat> mappedStats = recordStatisticService.buildDataComposition(projectId, project, analysis);
        Collection<RecordSetDataStat> dataStat = pm.getDataComposition(mappedStats);
        logger.info("{} Data Composition computed", dataStat.size());

        logger.info("Filter unmapped data compositions");
        UnmappedMetadatasDTO unmappedMetadatas = new UnmappedMetadatasDTO(
                dataStat.stream()
                        .map(it -> {
                            if (it.isUnmapped()) {
                                String name = metadata.stream().filter(m -> m.getCode().equals(it.getCode())).findFirst().get().getValue();
                                return new UnmappedMetadataDTO(name, it.getCode(), it.getCount(), it.getExamples());
                            }
                            return null;
                        })
                        .filter(Objects::nonNull)
                        .sorted(Comparator.comparing(UnmappedMetadataDTO::getCount).reversed())
                        .toList());
        logger.info("Filter unknown data composition");
        UnkownMetadatasDTO unknownMetadatas = new UnkownMetadatasDTO(
                dataStat.stream()
                        .map(it -> {
                            if (it.isUnknown()) {
                                return new UnkownMetadataDTO(it.getCode(), it.getCount(), it.getExamples());
                            }
                            return null;
                        })
                        .filter(Objects::nonNull)
                        .sorted(Comparator.comparing(UnkownMetadataDTO::getCount).reversed())
                        .toList());

        logger.info("Update statistics");
        Pair<UnmappedMetadatasDTO, UnkownMetadatasDTO> unknownAndUnmapped = Pair.of(unmappedMetadatas,
                unknownMetadatas);
        project.addStats(unknownAndUnmapped);

        logger.info("Get unknown relator codes using batch processing");
        Map<String, String> unknownRelatorCodes = recordStatisticService.getUnknownRelatorCodes(projectId, ontologies);
        
        logger.info("Save analysis files");
        saveAnalysisFilesInS3(projectId, stats, unknownAndUnmapped, unknownRelatorCodes, dataStat);

        return stats;
    }

    private void saveAnalysisFilesInS3(
            String projectId,
            Map<StatisticsVocabulary, List<Statistics>> stats,
            Pair<UnmappedMetadatasDTO, UnkownMetadatasDTO> unknownAndUnmapped,
            Map<String, String> unknownRelatorCodes,
            Collection<RecordSetDataStat> dataStats

    ) throws ServerException, InsufficientDataException, ErrorResponseException, IOException, NoSuchAlgorithmException,
            InvalidKeyException, InvalidResponseException, XmlParserException, InternalException {
        s3StorageService.saveAsJsonFile(projectId, stats, "analysis.json");

        Date d = new Date();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy_MMM_dd_HH'h'mm", Locale.ENGLISH);
        String formattedDate = sdf.format(d);

        // save duplicate of analysis for archive purpose
        s3StorageService.saveAsJsonFile(projectId, stats, String.format("analysis_%s.json", formattedDate));

        // store unmapped metadatas
        String filename = "analysis_unmapped_metadatas_" + sdf.format(d) + ".json";
        s3StorageService.saveAsJsonFile(projectId, unknownAndUnmapped.getLeft(), filename);
        // store unknown metadatas
        filename = "analysis_unknown_metadatas_" + sdf.format(d) + ".json";
        s3StorageService.saveAsJsonFile(projectId, unknownAndUnmapped.getRight(), filename);
        // store unknown relator codes
        filename = "analysis_unknown_relator_codes_" + sdf.format(d) + ".json";
        s3StorageService.saveAsJsonFile(projectId, unknownRelatorCodes, filename);

        // store datastat
        filename = "analysis_data_stat_" + sdf.format(d) + ".json";
        s3StorageService.saveAsJsonFile(projectId, dataStats, filename);
    }

    /**
     * Method that loads the rule json file from a project to export it as a RDF
     * file
     *
     * @param projectId
     * @param incoming
     * @param rules
     * @param outcoming
     * @throws InvalidKeyException
     * @throws ServerException
     * @throws InsufficientDataException
     * @throws ErrorResponseException
     * @throws NoSuchAlgorithmException
     * @throws InvalidResponseException
     * @throws XmlParserException
     * @throws InternalException
     * @throws IOException
     */
    public void exportRulesAsRDF(
            @NotNull(message = "The projectId should not be null.") String projectId,
            @NotNull(message = "The incoming metadata relative file path should not be null.") String incoming,
            @NotNull(message = "The rules relative file path should not be null.") String rules,
            @NotNull(message = "The outcoming relative file path should not be null") String outcoming)
            throws InvalidKeyException, ServerException, InsufficientDataException, ErrorResponseException,
            NoSuchAlgorithmException, InvalidResponseException, XmlParserException, InternalException, IOException {

        // get Metadata
        List<Metadata> metadata = getMetadataFields(projectId, incoming);

        Outcoming ontologies;
        if (outcoming != null) {
            ontologies = getOutcomingOntologies(projectId, outcoming);
        } else {
            ontologies = Outcoming.getDefault();
        }

        // create catalog
        RecordCatalog catalog = new RecordCatalog();
        catalog.setId(projectId);
        // catalog.setBuffers(List.of(new RecordBuffer(records)));
        catalog.setMetadataRepository(new MetadataRepository(metadata));

        // Create project
        final Project project = new Project();
        project.initializeImport(catalog);
        project.setSave(true);
        project.setAutomated(false);
        project.setUtils(new MARCUtils());

        ModelRepository system = new ModelRepository();
        Database database = new Database();
        final Version v = system.getVersion(ModelVersionV4.version);

        // get ModelCases
        String com3tSpecificURI = "http://com3t.io/";
        MockMigrationModel migrationModel = getMigrationCases(project, database, v, projectId, rules);

        // intiialize jena a custom com3t properties for this graph
        Model model = RDFUtils.initializeRDFModel(ontologies);
        Property entityEntityRelationshipProperty = model.createProperty(com3tSpecificURI + "relatedEntity");
        Property caseEntityRelationshipProperty = model.createProperty(com3tSpecificURI + "entityIncluded");
        Property caseCaseRelationshipProperty = model.createProperty(com3tSpecificURI + "relatedCase");
        Property entityAttributeProperty = model.createProperty(com3tSpecificURI + "attribute");

        // First, look at the mappings of each case to find entities and related
        // entities
        for (ModelCase mcase : migrationModel.getCases()) {

            String mcaseName = mcase.getIdentifier();

            // create of get ModelCase as a node
            Resource resourceCase = ResourceFactory.createResource(com3tSpecificURI + mcaseName);
            if (!model.containsResource(resourceCase)) {
                resourceCase = model.createResource(com3tSpecificURI + mcaseName);
                resourceCase.addProperty(RDF.type, com3tSpecificURI + "case");
            } else {
                resourceCase = model.getResource(com3tSpecificURI + mcaseName);
            }

            for (Mapping mapping : mcase.getMappings()) {

                // Create a node by the use of entity references in rules
                String uri = com3tSpecificURI + mcaseName + "/" + mapping.getReference();
                Resource resourceEntity = ResourceFactory.createResource(uri);
                if (!model.containsResource(resourceEntity)) {
                    resourceEntity = model.createResource(uri);
                    resourceEntity.addProperty(RDF.type, com3tSpecificURI + "entity");
                } else {
                    resourceEntity = model.getResource(uri);
                }
                model.add(resourceCase, caseEntityRelationshipProperty, resourceEntity);

                // If the mapping is about a simple attribure
                if (mapping.getObject().getTarget().isBlank()) {
                    resourceEntity.addProperty(entityAttributeProperty, mapping.getObject().getUri());
                } else {
                    // if the mapping is about a relationship between entities
                    String destUri = com3tSpecificURI + mcaseName + "/" + mapping.getObject().getTarget();
                    Resource resourceDestEntity = ResourceFactory.createResource(destUri);
                    if (!model.containsResource(resourceDestEntity)) {
                        resourceDestEntity = model.createResource(destUri);
                        resourceDestEntity.addProperty(RDF.type, com3tSpecificURI + "entity");
                    } else {
                        resourceDestEntity = model.getResource(destUri);
                    }

                    model.add(resourceEntity, entityEntityRelationshipProperty, resourceDestEntity);
                }

            }
        }

        // Now let's look at the relationships between cases
        for (var relationship : migrationModel.getRelationships().entrySet()) {

            String mcaseIdentifier = relationship.getKey();
            List<String> mcaseChildsIdentifiers = relationship.getValue();

            Resource resourceCase = ResourceFactory.createResource(com3tSpecificURI + mcaseIdentifier);
            if (!model.containsResource(resourceCase)) {
                resourceCase = model.createResource(com3tSpecificURI + mcaseIdentifier);
                resourceCase.addProperty(RDF.type, com3tSpecificURI + "case");
            } else {
                resourceCase = model.getResource(com3tSpecificURI + mcaseIdentifier);
            }

            for (String childCaseIdentifier : mcaseChildsIdentifiers) {

                Resource resourceChildCase = ResourceFactory.createResource(com3tSpecificURI + childCaseIdentifier);
                if (!model.containsResource(resourceChildCase)) {
                    resourceChildCase = model.createResource(com3tSpecificURI + childCaseIdentifier);
                    resourceChildCase.addProperty(RDF.type, com3tSpecificURI + "case");
                } else {
                    resourceChildCase = model.getResource(com3tSpecificURI + childCaseIdentifier);
                }
                model.add(resourceCase, caseCaseRelationshipProperty, resourceChildCase);
            }

        }

        // Export the RDF model as a RDL/XML file
        String path = new ClassPathResource("ModelRDFExport.xml").getPath();

        Writer w1;
        try {
            w1 = new FileWriter(path);
            model.write(w1, "RDF/XML-ABBREV");
            w1.close();
        } catch (IOException e) {
            e.printStackTrace();
        }

        s3StorageService.uploadFile(projectId, "ModelRDFExport.xml", path);
    }

    /**
     * Uses the projectId to fetch the file outcoming from bucket and deserialize it
     * to an Outcoming object
     *
     * @param projectId
     * @param outcoming
     * @return
     * @throws IOException
     * @throws ServerException
     * @throws InsufficientDataException
     * @throws ErrorResponseException
     * @throws NoSuchAlgorithmException
     * @throws InvalidKeyException
     * @throws InvalidResponseException
     * @throws XmlParserException
     * @throws InternalException
     */
    private Outcoming getOutcomingOntologies(String projectId, String outcoming) throws IOException, ServerException,
            InsufficientDataException, ErrorResponseException, NoSuchAlgorithmException, InvalidKeyException,
            InvalidResponseException, XmlParserException, InternalException {

        if (outcoming == null) {
            return Outcoming.getDefault();
        }

        // Prepare the initial model
        // Download the metadata repository (to read record)
        String localFilename = FilePathUtil.getLocalTempFilename(projectId, outcoming);
        ClassPathResource modelClassPath = s3StorageService.downloadAndReplaceTempFile(projectId, outcoming,
                localFilename);
        File model = new File(modelClassPath.getPath());

        ObjectMapper objectMapper = new ObjectMapper();
        JsonParser parser = new JsonFactory().createParser(model);
        Outcoming dto = objectMapper.readValue(parser, Outcoming.class);

        parser.close();
        if (model.exists() && model.delete()) {
            logger.info("[COMET] - info: local metadata file was deleted");
        }
        return dto;
    }

    /**
     * Asynchronously export to RDA/XML notices of a specified project
     * Uses notifyUrl to send a HTTP POST request once the job is done or failed
     *
     * @param projectId
     * @param notifyUrl
     * @param outcoming
     * @param version
     * @throws ServerException
     * @throws InsufficientDataException
     * @throws ErrorResponseException
     * @throws IOException
     * @throws NoSuchAlgorithmException
     * @throws InvalidKeyException
     * @throws InvalidResponseException
     * @throws XmlParserException
     * @throws InternalException
     */
    @Async
    public void exportAsync(String projectId, String notifyUrl, String outcoming, final String baseURI, ApiVersion version)
            throws ServerException, InsufficientDataException, ErrorResponseException, IOException,
            NoSuchAlgorithmException, InvalidKeyException, InvalidResponseException, XmlParserException,
            InternalException {
        long startTime = System.currentTimeMillis();
        long id = jobStatusService.newJob(projectId, Job.EXPORT);
        try {
            ProjectMessageDTO message = export(projectId, outcoming, baseURI);
            jobStatusService.completeJob(id, "Export successfully completed");
            CallbackHandler.sendSuccess(version, message, notifyUrl, startTime);
            logger.info("Export completed");

        } catch (Exception e) {
            jobStatusService.failJob(id, "Export failed", ExceptionUtils.getMessage(e));
            CallbackHandler.sendError("/project/migration/export", version, e, notifyUrl, startTime);
            logger.info("Export failed");
            throw e;
        }
    }

    /**
     * Export the migrated entities of a project to RDA/XML format and saves it in a
     * MinIO bucket
     *
     * @param projectId
     * @param outcoming
     * @return
     * @throws ServerException
     * @throws InsufficientDataException
     * @throws ErrorResponseException
     * @throws IOException
     * @throws NoSuchAlgorithmException
     * @throws InvalidKeyException
     * @throws InvalidResponseException
     * @throws XmlParserException
     * @throws InternalException
     */
    private ProjectMessageDTO export(String projectId, String outcoming, final String baseURI) throws ServerException,
            InsufficientDataException, ErrorResponseException, IOException, NoSuchAlgorithmException,
            InvalidKeyException, InvalidResponseException, XmlParserException, InternalException {
        logger.info("[COMET] - info: Exporting project migration of project " + projectId);

        entityStorageService.deleteElasticRecordsByProject(projectId);
        Outcoming ontologies;
        if (outcoming != null) {
            ontologies = getOutcomingOntologies(projectId, outcoming);
        } else {
            ontologies = Outcoming.getDefault();
        }

        // get migration entities
        List<MigrationEntity> migrationEntities = modelObjectStorageService.getMigrationEntities(projectId);
        logger.info("[COM3T] - " + migrationEntities.size() + " Migration Entities were fetched");

        // TODO debug !!
        /*
         * for(MigrationEntity me : migrationEntities){
         * if(me.getDomainIdentifier() != null &&
         * me.getDomainIdentifier().startsWith("http")) {
         * logger.info("[LRMDEBUG] Saved migrationEntity domainIdentifier: " +
         * me.getDomainIdentifier());
         * }
         * }
         */

        // get equivalence map
        Map<String, String> equivalences = equivalenceStorageService.getEquivalenceMap(projectId);
        logger.info("[COM3T] - Found {} equivalences",equivalences.size() );
        logger.info("[COM3T] - Saving all Elastic Entities");
        // create elastic entities and save them in db
        entityStorageService.saveAllDeduplicatedEntities(projectId, migrationEntities, equivalences, ontologies);

        System.gc();

        logger.info("[COM3T] - Fetching Elastic Entities of project: {}" , projectId);
        // fetch entities for export
        List<ElasticEntity> entities = new ArrayList<>();// = entityStorageService.findAllByProject(projectId);

        RDFGenerator rdfGenerator = new RDFGenerator();
        // Populate cache URI for overriding
        if (StringUtils.isNotBlank(baseURI)) {
            logger.info("[COM3T] - Create Mapping URI cache Elastic Entities of project: {}" , projectId);

            EntityStorageService.PitProjectIterator iterator = entityStorageService.iteratorByProject(projectId);
            do {
                rdfGenerator.cacheMappingURI(iterator.next(), baseURI);
            } while (iterator.hasNext());
        }

        logger.info("[COM3T] - Begin export Elastic Entities of project: {}" , projectId);
        EntityStorageService.PitProjectIterator iterator = entityStorageService.iteratorByProject(projectId);

        long maxCount = 100_000;
        int index = 0;
        do {
            while (entities.size() < maxCount && iterator.hasNext()) {
                entities.addAll(iterator.next());
            }
            exportToFile(rdfGenerator, ontologies, entities, projectId, index, baseURI);
            index++;
            entities.clear();
        } while (iterator.hasNext());

        iterator.close();

        return new ProjectMessageDTO(projectId, "The resulting RDF files was uploaded to the bucket " + projectId);
    }

    private void exportToFile(RDFGenerator rdfGenerator, Outcoming ontologies, List<ElasticEntity> entities, String projectId, int i, final String baseUri)
            throws ServerException, InsufficientDataException, ErrorResponseException, IOException,
            NoSuchAlgorithmException, InvalidKeyException, InvalidResponseException, XmlParserException,
            InternalException {
        logger.info("[COM3T] - Exporting {} entities to RDF/XML",entities.size());
        Model model = RDFUtils.initializeRDFModel(ontologies);
        rdfGenerator.generateRDFEntities(model, entities, baseUri);
        String path = new ClassPathResource(projectId + "-MigrationExport").getPath();
        RDFUtils.writeRDFFile(model, path, i + 1);

        String localPath = new ClassPathResource(projectId + "-MigrationExport_" + (i + 1) + ".xml").getPath();
        s3StorageService.uploadFile(projectId, "MigrationExport_" + (i + 1) + ".xml", localPath);

        File f = new File(localPath);
        if (f.exists() && f.delete()) {
            logger.info("[COMET] - info: deleted temp file");
        }
        logger.info("Saving file MigrationExport_{}.xml in MinIO",(i + 1));
    }

    /**
     * Run the deduplication in asynchronous manner
     *
     * @param projectId
     * @param entityType
     * @param notifyUrl
     * @param version
     */
    @Async
    public void deduplicateAsync(
            String projectId,
            EntityType entityType,
            String notifyUrl,
            ApiVersion version)
            throws ServerException, InsufficientDataException, ErrorResponseException, IOException,
            NoSuchAlgorithmException, InvalidKeyException, InvalidResponseException, XmlParserException,
            InternalException {
        long startTime = System.currentTimeMillis();
        long id = jobStatusService.newJob(projectId, Job.DEDUPLICATION);
        try {
            if (entityType == EntityType.ALL) {
                // deduplicationService.deduplicate(projectId, EntityType.PLACE); // todo:
                // uncomment when frontend is able to send correct entityType
                // deduplicationService.deduplicate(projectId, EntityType.AGENT); // todo:
                // uncomment when frontend is able to send correct entityType
                deduplicationService.deduplicate(projectId, EntityType.WORK);
                entityType = EntityType.WORK; // todo: remove when frontend is able to send correct entityType
            } else {
                deduplicationService.deduplicate(projectId, entityType);
            }
            // Show some stats
            Map<String, String> equivalences = equivalenceStorageService.getEquivalenceMap(projectId);
            DeduplicationStatistics stats = new DeduplicationStatistics(projectId, entityType, equivalences);
            StatisticsDTO dto = stats.toDTO();
            s3StorageService.saveAsJsonFile(projectId, dto, "deduplication_statistics.json");

            jobStatusService.completeJob(id, "Deduplication is done");
            logger.info(String.format("[COM3T] Deduplication stats: %s", stats));
            CallbackHandler.sendSuccess(version, stats, notifyUrl, startTime);
            logger.info("Deduplication completed");
        } catch (Exception e) {
            jobStatusService.failJob(id, "Deduplication failed", ExceptionUtils.getMessage(e));
            CallbackHandler.sendError("/project/deduplication", version, e, notifyUrl, startTime);
            logger.info("Deduplication failed");
            throw e;
        }
    }
}
