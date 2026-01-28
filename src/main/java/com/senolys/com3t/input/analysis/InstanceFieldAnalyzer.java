package com.senolys.com3t.input.analysis;

import java.util.Iterator;

import com.senolys.com3t.input.analysis.core.FieldAggregateData;
import com.senolys.com3t.input.analysis.core.FieldAnalysisComponent;
import com.senolys.com3t.input.analysis.core.FieldAnalysisResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Analysis of a single Metadata. 
 * Each analyzer componant launched on a metadata should returns 1..n views for this metadata
 * @author Joffrey
 *
 */
public class InstanceFieldAnalyzer {
    private static final Logger logger = LoggerFactory.getLogger(InstanceFieldAnalyzer.class);
	/**
	 * Launch the analyzer of fields and returns the corresponding views.
	 * In this version, one analyzer should browse all fields to, at least, create all requested views.
	 * @param field
	 * @return
	 */
	public static FieldAnalysisResult process(FieldAggregateData field){
		
		FieldAnalysisResult result = new FieldAnalysisResult(field.getMetadata());
        for (FieldAnalysisComponent c : field.getAnalyzers()) {
            logger.info("Analyzing field: {}", c.getName());
            result.getViews().addAll(c.evaluate(field));
        }
		
		return result;
	}

}
