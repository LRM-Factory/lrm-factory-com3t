package com.senolys.com3t.service;

import com.senolys.com3t.functional.CaseManagement;
import com.senolys.com3t.functional.ConditionManagement;
import com.senolys.com3t.functional.RecordSetDataStat;
import com.senolys.com3t.functional.ViewManagement;
import com.senolys.com3t.input.analysis.InstanceAnalyzer;
import com.senolys.com3t.input.analysis.MetadataAnalyzer;
import com.senolys.com3t.input.analysis.core.Statistics;
import com.senolys.com3t.input.analysis.core.StatisticsVocabulary;
import com.senolys.com3t.input.analysis.metadata.RequirementStatistics;
import com.senolys.com3t.input.analysis.model.Analysis;
import com.senolys.com3t.input.analysis.model.DocumentRecord;
import com.senolys.com3t.input.analysis.model.RecordBuffer;
import com.senolys.com3t.input.format.Metadata;
import com.senolys.com3t.input.pattern.PatternStatistics;
import com.senolys.com3t.input.view.View;
import com.senolys.com3t.migration.model.Project;
import com.senolys.com3t.migration.service.Database;
import com.senolys.com3t.model.dto.Outcoming;
import com.senolys.com3t.storage.elastic.ElasticDatafield;
import com.senolys.com3t.storage.elastic.ElasticRecord;
import com.senolys.com3t.storage.elastic.ElasticSubfield;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.Map.Entry;

@Service
public class RecordStatisticService {

    private static final Logger logger = LoggerFactory.getLogger(RecordStatisticService.class);

    @Value("${com3t.elastic.batch.size}")
    private int BATCH_SIZE;

    @Autowired
    private RecordStorageService recordStorageService;


    public Analysis computeStatistics(String projectId, Project project, Database database) {
        // Initialize counters for batch processing
        long totalRecords = 0;

        // Process records in batches
        logger.info("Starting batch statistics computation for project: {} / {}", projectId, project.getIdentifier());
        //Analysis analysis = new Analysis();
        List<DocumentRecord> batch = new ArrayList<>();
        List<Analysis> analyses = new ArrayList<>();
        try (RecordStorageService.PitIterator iterator = recordStorageService.iteratorByProject(projectId)) {
            while (iterator.hasNext()) {
                while (iterator.hasNext() && batch.size() < BATCH_SIZE) {
                    batch.addAll(iterator.nextDocumentRecord());
                    logger.info("- Build batch data: {} items", batch.size());
                }
                totalRecords += batch.size();
                logger.info("- Processed batch, batch size: {}", batch.size());
                Analysis partial = analyzeRecords(batch, project);
                analyses.add(partial);
                batch.clear();
                logger.info("- Processed batch, total records so far: {}", totalRecords);
            }
        } finally {
            batch.clear();
        }
        logger.info("- Completed batch analysis, {} statistics computed.", analyses.size());
        Analysis analysis = analyzeMetadata(analyses,project);
        Map<String, View> views = analyzeView(analysis, project);
        processView(project, database, analysis, views);
        logger.info("- Completed batch statistics computation for project: {}", project.getIdentifier());
        return analysis;
    }

    public Map<StatisticsVocabulary, List<Statistics>> generateStatistics(Project project, Analysis analysis) {
        logger.info("Starting batch statistics generation for project: {}", project.getIdentifier());

        Map<StatisticsVocabulary, List<Statistics>> projectStatistics = new HashMap<>();
        projectStatistics.put(StatisticsVocabulary.METADATA_STATISTICS, new ArrayList<>());
        projectStatistics.put(StatisticsVocabulary.PATTERN_STATISTICS, new ArrayList<>());
        projectStatistics.put(StatisticsVocabulary.REQUIREMENT_STATISTICS, new ArrayList<>());

        // Generate statistics from collected data
        generateMetadataStatistics(projectStatistics, project, analysis);
        generatePatternStatistics(projectStatistics, project, analysis);
        generateRequirementStatistics(projectStatistics, project, analysis);

        logger.info("Completed batch statistics generation for project: {}", project.getIdentifier());
        return projectStatistics;
    }

    private Analysis analyzeRecords(List<DocumentRecord> batch,
                                    Project project) {
        List<RecordBuffer> buffers = List.of(new RecordBuffer(batch));
        final MetadataAnalyzer analyzer = new MetadataAnalyzer();
        return analyzer.exec(buffers, project.getCatalog().getMetadataRepository());
    }

    private Analysis analyzeMetadata(List<Analysis> analyses, Project project) {
        logger.info("- Statistics aggregation in progress.");
        final MetadataAnalyzer metadataAnalyzer = new MetadataAnalyzer();
        Analysis analysis = metadataAnalyzer.metadataAggregation(analyses, project.getCatalog().getMetadataRepository());
        logger.info("- statistics aggregation completed.");
        return analysis;
    }

    private Map<String, View> analyzeView(Analysis analysis, Project project) {
        logger.info("- starting view analysis for project: {}", project.getIdentifier());
        final InstanceAnalyzer analyzer = new InstanceAnalyzer();
        Map<String, View> views = analyzer.exec(analysis);
        logger.info("- Completed view analysis for project: {}", project.getIdentifier());
        return views;
    }

    private void processView(Project project, Database database, Analysis analysis, Map<String, View> views) {
        ViewManagement vm = new ViewManagement(database);
        logger.info("Updating views in the database for project: {}", project.getIdentifier());
        for (View v : views.values()) {
            vm.updateDatabase(v, project);
        }

        // map the project to existing conditions
        logger.info("Linking views to project conditions and cases for project: {}", project.getIdentifier());
        ConditionManagement cm = new ConditionManagement(database);
        cm.linkConditionsToProject(new ArrayList(views.values()), project.getIdentifier());

        // read all cases to link the related mappings to the project
        logger.info("Linking cases to project views for project: {}", project.getIdentifier());
        CaseManagement cam = new CaseManagement(database);
        cam.browseCasesForActivation(new ArrayList(views.values()), project);

        // detect the views (the metadata) that are not already mapped
        logger.info("Detecting non-mapped views for project: {}", project.getIdentifier());
        for (View v : views.values()) {
            if (project.getMappedViews().contains(v.getMetadata().getValue())) {
                analysis.getMappedViews()
                        .add(v.getMetadata().getValue());
            } else if (!v.getMetadata().isIgnorable()) {
                analysis.addNonMappedView(v.getMetadata());
            }
        }
        logger.info("Completed view processing for project: {}", project.getIdentifier());
    }

    private void generateMetadataStatistics(Map<StatisticsVocabulary, List<Statistics>> projectStatistics,
                                            Project project, Analysis analysis) {

        // Number of records
        Statistics nbRecords = new Statistics(StatisticsVocabulary.METADATA_STATISTICS);
        nbRecords.setTitle("Composition");
        nbRecords.setName("Number of analyzed records");
        nbRecords.setDescription("Number of records contained in the catalog");
        nbRecords.setValue(String.valueOf(String.valueOf(analysis.getNumberOfRecords())));
        nbRecords.setIdentifier(project.getIdentifier() + nbRecords.getName());
        projectStatistics.get(StatisticsVocabulary.METADATA_STATISTICS).add(nbRecords);

        // Number of unique fields
        Statistics nbFields = new Statistics(StatisticsVocabulary.METADATA_STATISTICS);
        nbFields.setTitle("Composition");
        nbFields.setName("Number of unique field");
        nbFields.setDescription("Total of unique fields in the catalog");
        nbFields.setValue(String.valueOf(analysis.getUniqueFields().size()));
        nbFields.setIdentifier(project.getIdentifier() + nbFields.getName());
        projectStatistics.get(StatisticsVocabulary.METADATA_STATISTICS).add(nbFields);

        // Total number of fields
        Statistics totalNbFields = new Statistics(StatisticsVocabulary.METADATA_STATISTICS);
        totalNbFields.setTitle("Composition");
        totalNbFields.setName("Total number of UNIMARC fields across all records");
        totalNbFields.setDescription("Total number of UNIMARC fields across all records");
        totalNbFields.setValue(String.valueOf(
                analysis.getUniqueFieldsCount().entrySet().stream().mapToLong(Entry::getValue)
                        .sum()));
        totalNbFields.setIdentifier(StatisticsVocabulary.METADATA_STATISTICS_TOTAL_FIELDS_OCCURRENCES.name());
        projectStatistics.get(StatisticsVocabulary.METADATA_STATISTICS).add(totalNbFields);

        // Total number of fields, excluding ignored metadatas
        List<String> ignorableCodes = project.getCatalog().getMetadataRepository().getFields().stream()
                .filter(Metadata::isIgnorable)
                .map(Metadata::getCode)
                .toList();
        long totalFieldsExcludingIgnored = analysis.getUniqueFieldsCount().entrySet().stream()
                .filter(entry -> !ignorableCodes.contains(entry.getKey())) // filter out ignored fields
                .mapToLong(Entry::getValue) // count the number of fields
                .sum();
        Statistics totalNbFieldsExcludingIgnored = new Statistics(StatisticsVocabulary.METADATA_STATISTICS);
        totalNbFieldsExcludingIgnored.setTitle("Composition");
        totalNbFieldsExcludingIgnored.setName("Total number of UNIMARC fields across all records, excluding ignored fields");
        totalNbFieldsExcludingIgnored.setDescription("Total number of UNIMARC fields across all records, excluding ignored fields");
        totalNbFieldsExcludingIgnored.setValue(String.valueOf(totalFieldsExcludingIgnored));
        totalNbFieldsExcludingIgnored.setIdentifier(StatisticsVocabulary.METADATA_STATISTICS_TOTAL_FIELDS_OCCURRENCES_NOT_IGNORED.name());
        projectStatistics.get(StatisticsVocabulary.METADATA_STATISTICS).add(totalNbFieldsExcludingIgnored);

        // Known fields
        Statistics nbKnownFields = new Statistics(StatisticsVocabulary.METADATA_STATISTICS);
        nbKnownFields.setTitle("Metadata");
        nbKnownFields.setName("Number of recognized fields");
        nbKnownFields.setDescription("Total of fields for which the metadata is handled by the system");
        nbKnownFields.setValue(String.valueOf(analysis.getKnownFields().size()));
        nbKnownFields.setIdentifier(project.getIdentifier() + nbKnownFields.getName());
        projectStatistics.get(StatisticsVocabulary.METADATA_STATISTICS).add(nbKnownFields);

        // Unmapped and unknown fields - these still need to be calculated from project analysis
        // as they depend on project configuration and mappings
        Statistics nbUnmappedFields = new Statistics(StatisticsVocabulary.METADATA_STATISTICS);
        nbUnmappedFields.setTitle("Metadata");
        nbUnmappedFields.setName("Number of unmapped fields");
        nbUnmappedFields.setDescription("Total of fields where the system not already has a related migration rule");
        nbUnmappedFields.setValue(String.valueOf(analysis.getNonMappedViews().size()));
        nbUnmappedFields.setLevel("error");
        nbUnmappedFields.setIdentifier(project.getIdentifier() + nbUnmappedFields.getName());
        projectStatistics.get(StatisticsVocabulary.METADATA_STATISTICS).add(nbUnmappedFields);

        Statistics nbUnknownFields = new Statistics(StatisticsVocabulary.METADATA_STATISTICS);
        nbUnknownFields.setTitle("Metadata");
        nbUnknownFields.setName("Number of unknown fields");
        nbUnknownFields.setDescription("These fields are not yet handled by the tool and will not be considered in the migration. More information in the field report");
        nbUnknownFields.setValue(String.valueOf(analysis.getUnknownFields().size()));
        nbUnknownFields.setLevel("error");
        nbUnknownFields.setIdentifier(project.getIdentifier() + nbUnknownFields.getName());
        projectStatistics.get(StatisticsVocabulary.METADATA_STATISTICS).add(nbUnknownFields);
    }

    private void generatePatternStatistics(Map<StatisticsVocabulary, List<Statistics>> projectStatistics,
                                           Project project, Analysis analysis) {
        for (Iterator<Map.Entry<String, PatternStatistics>> it = analysis.getPatternFrequency().entrySet().iterator(); it
                .hasNext(); ) {
            Map.Entry<String, PatternStatistics> entry = it.next();
            String pattern = entry.getKey();
            PatternStatistics stat = entry.getValue();
            if (stat.getFrequency() > 0) {
                Statistics patternFreq = new Statistics(
                        StatisticsVocabulary.PATTERN_STATISTICS);
                patternFreq.setTitle("Pattern");
                patternFreq.setName(pattern);
                patternFreq.setValue(String.valueOf(stat.getFrequency()));
                patternFreq.setDescription(stat.getDescription());
                patternFreq.setIdentifier(project.getIdentifier()
                        + patternFreq.getName());
                projectStatistics.get(StatisticsVocabulary.PATTERN_STATISTICS)
                        .add(patternFreq);
            }
        }
    }

    private void generateRequirementStatistics(Map<StatisticsVocabulary, List<Statistics>> projectStatistics,
                                               Project project, Analysis analysis) {

        for (Iterator<Map.Entry<String, RequirementStatistics>> it = analysis.getMissingRequirementFrequency().entrySet().iterator(); it
                .hasNext(); ) {
            Map.Entry<String, RequirementStatistics> entry = it.next();
            String requirement = entry.getKey();
            RequirementStatistics reqFreq = entry.getValue();
            if (reqFreq.getFrequency() > 0) {
                Statistics reqFreqStat = new Statistics(
                        StatisticsVocabulary.REQUIREMENT_STATISTICS);
                reqFreqStat.setTitle("Missing");
                reqFreqStat.setName(requirement);
                reqFreqStat.setValue(String.valueOf(reqFreq.getFrequency()));
                reqFreqStat.setDescription(reqFreq.getDescription());
                reqFreqStat.setIdentifier(project.getIdentifier() + reqFreqStat.getName());
                projectStatistics.get(StatisticsVocabulary.REQUIREMENT_STATISTICS)
                        .add(reqFreqStat);
            }
        }
    }

    /**
     * Build data composition statistics using batch processing
     *
     * @param project The project
     * @return Map of record set data statistics
     */
    public Map<String, RecordSetDataStat> buildDataComposition(String projectId, Project project, Analysis analysis) {
        logger.info("Starting batch data composition for project: {}", project.getIdentifier());

        Map<String, RecordSetDataStat> mappedStats = new HashMap<>();
        // Convert to HashSet for O(1) lookup instead of O(n)
        Set<String> unknownMetadatas = new HashSet<>(analysis.getUnknownFields());

        // Convert to HashSet with codes for O(1) lookup instead of O(n) stream
        Set<String> unmappedMetadataCodes = analysis.getNonMappedViews().stream()
                .map(Metadata::getCode)
                .collect(java.util.stream.Collectors.toSet());

        try (RecordStorageService.PitIterator iterator = recordStorageService.iteratorByProject(projectId)) {
            while (iterator.hasNext()) {
                List<ElasticRecord> batch = iterator.nextElasticRecord();

                for (ElasticRecord record : batch) {
                    for (ElasticDatafield datafield : record.getDatafields()) {
                        for (ElasticSubfield subfield : datafield.getSubfields()) {
                            String code = datafield.getTag() + "$" + subfield.getCode();
                            if (!mappedStats.containsKey(code)) {
                                boolean unknown = unknownMetadatas.contains(code);
                                boolean unmapped = unmappedMetadataCodes.contains(code);
                                mappedStats.put(code, new RecordSetDataStat(code, unknown, unmapped));
                            }
                            mappedStats.get(code).addExample(record.getId(), subfield.getValue());
                        }
                    }
                }
            }
        }

        logger.info("Completed batch data composition for project: {}", project.getIdentifier());
        return mappedStats;
    }

    /**
     * Get unknown relator codes using batch processing
     *
     * @param projectId  The project ID
     * @param ontologies The ontologies
     * @return Map of unknown relator codes
     */
    public Map<String, String> getUnknownRelatorCodes(String projectId, Outcoming ontologies) {
        logger.info("Starting batch unknown relator codes analysis for project: {}", projectId);

        Map<String, String> unknownRelatorCodes = new HashMap<>();

        try (RecordStorageService.PitIterator iterator = recordStorageService.iteratorByProject(projectId)) {
            while (iterator.hasNext()) {
                List<ElasticRecord> batch = iterator.nextElasticRecord();

                for (ElasticRecord record : batch) {
                    for (ElasticDatafield dataField : record.getDatafields()) {
                        if (dataField.getTag().startsWith("7")) {
                            for (ElasticSubfield subfield : dataField.getSubfields()) {
                                if (subfield.getCode().equals("4")) {
                                    if (ontologies.relationshipByAlias(subfield.getValue()) == null) {
                                        unknownRelatorCodes.putIfAbsent(subfield.getValue(),
                                                dataField.getTag() + "$" + subfield.getCode());
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        logger.info("Completed batch unknown relator codes analysis for project: {}", projectId);
        return unknownRelatorCodes;
    }
}
