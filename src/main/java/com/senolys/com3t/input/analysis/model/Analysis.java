package com.senolys.com3t.input.analysis.model;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.senolys.com3t.input.analysis.core.FieldAggregateData;
import com.senolys.com3t.input.analysis.core.RecordAggregateData;
import com.senolys.com3t.input.analysis.metadata.RequirementStatistics;
import com.senolys.com3t.input.format.Metadata;
import com.senolys.com3t.input.format.MetadataRepository;
import com.senolys.com3t.input.pattern.PatternStatistics;

/**
 * Global object which contains any analysis information from the catalog
 * @author Joffrey
 *
 */
public class Analysis {
	
	private Map<String,FieldAggregateData> fields;
	
	private HashMap<String, Long> uniqueFieldsCount;
	
	private Set<String> unknownFields;
	
	private Set<String> knownFields;
	
	private List<RecordAggregateData> records;
	
	private Set<String> mappedViews;
	
	private Set<Metadata> nonMappedViews;
	
	private Integer numberOfRecords;
	
	private Map<String, PatternStatistics> patternFrequency;
	
	private Map<String, RequirementStatistics> missingRequirementFrequency;

	public Analysis() {
		super();
		this.fields = new HashMap<String,FieldAggregateData>();
		this.records = new ArrayList<RecordAggregateData>();
		this.uniqueFieldsCount = new HashMap<>();
		this.unknownFields = new HashSet<String>();
		this.knownFields = new HashSet<String>();
		this.mappedViews = new HashSet<String>();
		this.nonMappedViews = new HashSet<>();
		this.numberOfRecords = 0;
		this.patternFrequency = new HashMap<String, PatternStatistics>();
		this.missingRequirementFrequency = new HashMap<String, RequirementStatistics>();
	}
	
	public Set<String> getUniqueFields() {
		return uniqueFieldsCount.keySet();
	}

	public void addUniqueFieldCount(String field){
		if(uniqueFieldsCount.containsKey(field)){
			uniqueFieldsCount.put(field, uniqueFieldsCount.get(field)+1);
		}else{
			uniqueFieldsCount.put(field, 1L);
		}
	}

	public HashMap<String, Long> getUniqueFieldsCount() {
		return uniqueFieldsCount;
	}

	/**
	 * Method to transform the interesting stats of fields into strings to facilitate the export
	 */
	public void normalizeFieldsReport(MetadataRepository marcModel){
		
		for (Iterator<FieldAggregateData> iterator = fields.values().iterator(); iterator.hasNext();) {
			FieldAggregateData field = iterator.next();
			
			field.getReport().setMetadata(field.getMetadata().getValue());
			field.getReport().setCardinality(field.getCardinality().name());
			field.getReport().setAmountOfData(String.valueOf(field.getDatas().size()));
			
			if(knownFields.contains(field.getMetadata().getValue())){
				field.getReport().setStatus("KNOWN");
			}else{
				field.getReport().setStatus("UNKNOWN");
			}
			
			if(nonMappedViews.contains(field.getMetadata().getValue())){
				field.getReport().setMapped("NOT MAPPED");
			}
			if(mappedViews.contains(field.getMetadata().getValue())){
				field.getReport().setMapped("MAPPED");
			}
		}
		
		for (Iterator<String> iterator = unknownFields.iterator(); iterator.hasNext();) {
			String ukf = iterator.next();
			
			FieldAggregateData fag = new FieldAggregateData(null,marcModel);
			fag.getReport().setMetadata(ukf);
			fag.getReport().setMapped("NOT MAPPED");
			fag.getReport().setStatus("UNKNOWN");
			fag.getReport().setCardinality("UNDEFINED");
			
			this.fields.put(ukf, fag);
			
		}
		
	}

    public Map<String, FieldAggregateData> getFields() {
		return fields;
	}

	public void setFields(Map<String, FieldAggregateData> fields) {
		this.fields = fields;
	}

	public List<RecordAggregateData> getRecords() {
		return records;
	}

	public void setRecords(List<RecordAggregateData> records) {
		this.records = records;
	}

	public Set<String> getUnknownFields() {
		return unknownFields;
	}

	public void setUnknownFields(Set<String> unknownFields) {
		this.unknownFields = unknownFields;
	}

	public Set<Metadata> getNonMappedViews() {
		return nonMappedViews;
	}

	public void addNonMappedView(Metadata view){
		this.nonMappedViews.add(view);
	}

	public void setNonMappedViews(Set<Metadata> nonMappedViews) {
		this.nonMappedViews = nonMappedViews;
	}

	public Integer getNumberOfRecords() {
		return numberOfRecords;
	}

	public void setNumberOfRecords(Integer numberOfRecords) {
		this.numberOfRecords = numberOfRecords;
	}

	public Set<String> getKnownFields() {
		return knownFields;
	}

	public void setKnownFields(Set<String> knownFields) {
		this.knownFields = knownFields;
	}

	public Set<String> getMappedViews() {
		return mappedViews;
	}

	public void setMappedViews(Set<String> mappedViews) {
		this.mappedViews = mappedViews;
	}

	public Map<String, PatternStatistics> getPatternFrequency() {
		return patternFrequency;
	}

	public void setPatternFrequency(Map<String, PatternStatistics> patternFrequency) {
		this.patternFrequency = patternFrequency;
	}

	public Map<String, RequirementStatistics> getMissingRequirementFrequency() {
		return missingRequirementFrequency;
	}

	public void setMissingRequirementFrequency(
			Map<String, RequirementStatistics> missingRequirementFrequency) {
		this.missingRequirementFrequency = missingRequirementFrequency;
	}
}
