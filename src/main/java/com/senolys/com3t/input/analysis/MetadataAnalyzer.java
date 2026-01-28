package com.senolys.com3t.input.analysis;

import java.util.Collections;
import java.util.List;
import java.util.Map.Entry;
import java.util.stream.Collectors;

import com.senolys.com3t.input.analysis.core.FieldAggregateData;
import com.senolys.com3t.input.analysis.core.MetadataAnalysisComponent;
import com.senolys.com3t.input.analysis.core.RecordAggregateData;
import com.senolys.com3t.input.analysis.metadata.Requirement;
import com.senolys.com3t.input.analysis.metadata.RequirementStatistics;
import com.senolys.com3t.input.analysis.model.Analysis;
import com.senolys.com3t.input.analysis.model.CardinalityVocabulary;
import com.senolys.com3t.input.analysis.model.RecordBuffer;
import com.senolys.com3t.input.format.MetadataRepository;
import com.senolys.com3t.input.pattern.BiblioPattern;
import com.senolys.com3t.input.pattern.PatternStatistics;

public class MetadataAnalyzer {

    /**
     * CATALOG ANALYSIS STEP 1 Clustering of records (for performance purposes)
     * from catalog to extract information about metadata and instances
     * 
     * @param url
     * @param type
     */
    public Analysis exec(List<RecordBuffer> buffers, final MetadataRepository marcModel) {

        Analysis analysis = null;
        List<Analysis> aggregates = null;

        if (buffers != null) {
            aggregates = buffers.stream().map(buffer -> {
                return MetadataBufferAnalyzer.process(buffer, marcModel);
            }).collect(Collectors.toList());
            analysis = metadataAggregation(aggregates, marcModel);

            //buffers.clear();
        }

        return analysis;
    }

    // #### UTILS


    public Analysis metadataAggregation(final List<Analysis> aggregates, final MetadataRepository marcModel) {

        Analysis result = null;
        // Consolidate the fields
        result = this.consolidateListOfData(aggregates, marcModel);
        // Sort the records according to metadata quality
        Collections.sort(result.getRecords(), (r1, r2) -> r2.getLevel().compareTo(r1.getLevel()));

        return result;
    }

    /**
     * Associates (without merging) the values of several Maps containing equal
     * keys
     * 
     * @param lom
     *            The list of Map to consolidate
     * @return
     */
    private Analysis consolidateListOfData(final List<Analysis> lod, final MetadataRepository marcModel) {
        final Analysis result = new Analysis();

        for (final Analysis a : lod) {
            for (final RecordAggregateData recordAggregateData : a.getRecords()) {
                final RecordAggregateData recordMeta = recordAggregateData;

                for (final MetadataAnalysisComponent metadataAnalysisComponent : recordMeta.getRepository().getComponants()) {
                    final MetadataAnalysisComponent metacomp = metadataAnalysisComponent;

                    // look for the pattern analysis components to count them (for statistics)
                    if (metacomp instanceof BiblioPattern && metacomp.getWarning() != null) {

                        final String data = metacomp.getWarning().getTitle() + " - " + metacomp.getWarning().getMessage();
                        PatternStatistics pattStat = result.getPatternFrequency().get(data);
                        if (pattStat == null) {
                            pattStat = new PatternStatistics(data);
                            pattStat.setDescription(((BiblioPattern) metacomp).getDescription());
                            result.getPatternFrequency().put(data, pattStat);
                        }
                        pattStat.setFrequency(pattStat.getFrequency() + 1);
                    }

                    // look at the Requirements analysis (the missing important fields)
                    else if (metacomp instanceof Requirement && ((Requirement) metacomp).getNotSatisfied()) {
                        final String data = metacomp.getName();
                        RequirementStatistics reqStat = result.getMissingRequirementFrequency().get(data);
                        if (reqStat == null) {
                            reqStat = new RequirementStatistics(data);
                            reqStat.setDescription(((Requirement) metacomp).getDescription());
                            result.getMissingRequirementFrequency().put(data, reqStat);
                        }
                        reqStat.setFrequency(reqStat.getFrequency() + 1);
                    }
                }
                result.setNumberOfRecords(result.getNumberOfRecords() + 1);
                result.getRecords().add(recordMeta);
            }

            // consolidate Field (=instance) analysis results
            for (final Entry<String, FieldAggregateData> entry : a.getFields().entrySet()) {
                final String key = entry.getKey();
                final FieldAggregateData dataRepository = entry.getValue();

                result.getKnownFields().add(dataRepository.getMetadata().getValue());
                if (!result.getFields().containsKey(key)) {
                    result.getFields().put(key, new FieldAggregateData(dataRepository.getMetadata(), marcModel));
                }
                final FieldAggregateData fd = result.getFields().get(key);
                if (dataRepository.getCardinality().equals(CardinalityVocabulary.MULTIPLE)) {
                    fd.setCardinality(CardinalityVocabulary.MULTIPLE);
                }
                fd.getDatas().addAll(dataRepository.getDatas());
            }

            for (final String unknownField : a.getUnknownFields()) {
                result.getUnknownFields().add(unknownField);
            }
            
            a.getUniqueFieldsCount().forEach((k, v) -> {
                if (result.getUniqueFieldsCount().containsKey(k)) {
                    result.getUniqueFieldsCount().put(k, result.getUniqueFieldsCount().get(k) + v);
                } else {
                    result.getUniqueFieldsCount().put(k, v);
                }
            });
            

        }

        return result;
    }

    /*private List<Buffer> clusterizeRecords(final MarcReader reader, final String key) {
        final List<Buffer> buffers = new ArrayList<>();
        // logger.info("Reading a MARCXML file "+key);
        int i = 0;
        Buffer b = new Buffer();
        while (reader.hasNext()) {
            if (i < 2000) {
                final Record r = reader.next();
                MARCUtils.cleanRecord(r);
                b.getRecords().add(r);
            } else {
                buffers.add(b);
                b = new Buffer();
                i = 0;
            }
            i++;
        }

        if (b.getRecords().size() > 0) {
            buffers.add(b);
        }
        // logger.info("Success to read: "+key);

        // logger.info(buffers.size() + " buffers created.");
        return buffers;
    }*/
}
