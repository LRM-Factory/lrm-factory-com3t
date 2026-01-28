package com.senolys.com3t.input.analysis;

import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import com.senolys.com3t.input.analysis.core.FieldAnalysisResult;
import com.senolys.com3t.input.analysis.model.Analysis;
import com.senolys.com3t.input.view.View;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class InstanceAnalyzer {
    private static final Logger logger = LoggerFactory.getLogger(InstanceAnalyzer.class);
	public Map<String,View> exec(Analysis analysis) {

		Map<String,View> views = new HashMap<>();

        logger.info("Analyzing {} field values ", analysis.getFields().values().size());
		List<FieldAnalysisResult> aggregates = analysis.getFields().values()
                .stream().map(InstanceFieldAnalyzer::process).toList();
        logger.info("Analyzed {} field values ", aggregates.size());

        for (FieldAnalysisResult fieldAnalysisResult : aggregates) {
            logger.debug("Found {} views for {}", fieldAnalysisResult.getViews().size(), fieldAnalysisResult.getMetadata());
            for (View v : fieldAnalysisResult.getViews()) {
                if (!views.containsKey(v.getIdentifier())) {
                    views.put(v.getIdentifier(), v);
                }
            }

        }
		
		// just for testing
		/*for (Iterator<FieldAnalysisResult> iterator = aggregates.iterator(); iterator.hasNext();) {
			FieldAnalysisResult r = (FieldAnalysisResult) iterator
					.next();
			if(r.getViews().size() > 0){
				logger.info(r.getMetadata().toString()+" :: "+r.getViews().get(0).getIdentifier());
				for (Iterator<Function> iterator2 = r.getViews().get(0).getFunctions().iterator(); iterator2
						.hasNext();) {
					Function f = (Function) iterator2.next();
					logger.info(f.toString());
				}
				
			}
			
		}*/
		
		return views;
	}
	

}
