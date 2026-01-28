package com.senolys.com3t.input.analysis.core;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import com.senolys.com3t.input.analysis.instance.BasicInstanceViewCreator;
import com.senolys.com3t.input.analysis.instance.CodedValueDetector;
import com.senolys.com3t.input.analysis.instance.NonAuthResponsibilityPatternDetection;
import com.senolys.com3t.input.analysis.instance.UnstructuredMetadataAnalyzer;
import com.senolys.com3t.input.format.Metadata;
import com.senolys.com3t.input.format.MetadataRepository;
import com.senolys.com3t.input.format.MetadataVocabulary;

/**
 * Class to affect a field analyzer (i.e., an algorithm for instances data) to
 * some metadata
 * 
 * @author Joffrey
 */
public class FieldAnalysisRepository {

    private final Map<FieldAnalysisComponent, List<Metadata>> assignments = new HashMap<>();

    public FieldAnalysisRepository(final MetadataRepository marcModel) {

        // Coded values
        final CodedValueDetector cvd = new CodedValueDetector();
        assignments.put(cvd, new ArrayList<Metadata>());
        assignments.get(cvd).add(marcModel.getMetadataFromName(MetadataVocabulary.TYPE_OF_RESOURCE.name()));
        assignments.get(cvd).add(marcModel.getMetadataFromName(MetadataVocabulary.CATALOGUING_COUNTRY.name()));
        assignments.get(cvd).add(marcModel.getMetadataFromName(MetadataVocabulary.CATALOGUING_AGENCY.name()));
        assignments.get(cvd).add(marcModel.getMetadataFromName(MetadataVocabulary.CODE_PLACE_OF_PUBLICATION.name()));
        assignments.get(cvd).add(marcModel.getMetadataFromName(MetadataVocabulary.COUNTRY_OF_PUBLICATION.name()));
        assignments.get(cvd).add(marcModel.getMetadataFromName(MetadataVocabulary.LANGUAGE_OF_THE_ORIGINAL_WORK.name()));
        assignments.get(cvd).add(marcModel.getMetadataFromName(MetadataVocabulary.LANGUAGE_OF_THE_RESOURCE.name()));
        assignments.get(cvd).add(marcModel.getMetadataFromName(MetadataVocabulary.PRIMARY_RESP_RELATOR_CODE.name()));
        assignments.get(cvd).add(marcModel.getMetadataFromName(MetadataVocabulary.PLACE_OF_PUBLICATION.name()));
        assignments.get(cvd).add(marcModel.getMetadataFromName(MetadataVocabulary.SECONDARY_RESP_RELATOR_CODE.name()));

        // Freely added metadata
        final UnstructuredMetadataAnalyzer uma = new UnstructuredMetadataAnalyzer();
        assignments.put(uma, new ArrayList<Metadata>());
        assignments.get(uma).add(marcModel.getMetadataFromName(MetadataVocabulary.SEC_STATEMENT_OF_RESPONSIBILITY.name()));

        // name pattern
        final NonAuthResponsibilityPatternDetection nrp = new NonAuthResponsibilityPatternDetection();
        assignments.put(nrp, new ArrayList<Metadata>());
        assignments.get(nrp).add(marcModel.getMetadataFromName(MetadataVocabulary.FIRST_STATEMENT_OF_RESPONSIBILITY.name()));

    }

    public List<FieldAnalysisComponent> getAnalyzers(final Metadata m) {

        if (m != null) {
        	        	
            final List<FieldAnalysisComponent> fcs = new ArrayList<>();

            // Each metadata has at least the basic analyzer which only focuses
            // the cardinality
            fcs.add(new BasicInstanceViewCreator());

            // Assignment of specific analyzers
            for (final Entry<FieldAnalysisComponent, List<Metadata>> entry : assignments.entrySet()) {
                final FieldAnalysisComponent key = entry.getKey();
                final List<Metadata> value = entry.getValue();
                for (final Metadata tm : value) {
                	
                    if (m.getValue() != null && m.getValue().equals(tm.getValue())) {
                        fcs.add(key);
                        break;
                    }
                }
            }
            return fcs;
        } else {
            return null;
        }
    }

}
