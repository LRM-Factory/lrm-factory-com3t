package com.senolys.com3t.model.dto;

import java.util.List;
import java.util.Map;
import java.util.Set;

import com.senolys.com3t.input.analysis.metadata.RequirementStatistics;
import com.senolys.com3t.input.analysis.model.Analysis;
import com.senolys.com3t.input.pattern.PatternStatistics;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class GlobalAnalysisDTO {

	private Integer numberOfRecords;
	
	private List<String> nonMappedViews;
	
	private Set<String> unknownFields;
	
	private Set<String> uniqueFields;
	
	private Map<String, PatternStatistics> patternFrequency;
	
	private Map<String, RequirementStatistics> missingRequirementFrequency;
	
	public static GlobalAnalysisDTO generateGlobalAnalysisFromDetailedAnalysis(Analysis analysis) {
		
		GlobalAnalysisDTO result = new GlobalAnalysisDTO();
		result.setNumberOfRecords(analysis.getNumberOfRecords());
		result.setNonMappedViews(analysis.getNonMappedViews().stream().map(v -> v.getValue() +" ("+v.getCode()+")").toList());
		result.setMissingRequirementFrequency(analysis.getMissingRequirementFrequency());
		result.setPatternFrequency(analysis.getPatternFrequency());
		result.setUnknownFields(analysis.getUnknownFields());
		result.setUniqueFields(analysis.getUniqueFields());
		
		return result;
		
	}
}
