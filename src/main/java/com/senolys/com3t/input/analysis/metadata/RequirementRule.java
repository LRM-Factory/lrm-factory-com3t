package com.senolys.com3t.input.analysis.metadata;

import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;

import com.senolys.com3t.input.format.MetadataVocabulary;

@SuppressWarnings("serial")
public class RequirementRule implements Serializable{
	
	private Boolean validated = false;
	
	private Map<MetadataVocabulary,Boolean> accepted;
	
	private Map<MetadataVocabulary,Boolean> conditions;

	public RequirementRule() {
		super();
		this.conditions = new HashMap<MetadataVocabulary,Boolean>();
		this.accepted = new HashMap<MetadataVocabulary,Boolean>();
	}
	
	public void addCondition(MetadataVocabulary s){
		this.conditions.put(s,false);
	}
	
	public void addAcceptedMetadata(MetadataVocabulary s){
		this.accepted.put(s,false);
	}

	public Map<MetadataVocabulary, Boolean> getAccepted() {
		return accepted;
	}

	public void setAccepted(Map<MetadataVocabulary, Boolean> accepted) {
		this.accepted = accepted;
	}

	public Map<MetadataVocabulary, Boolean> getConditions() {
		return conditions;
	}

	public void setConditions(Map<MetadataVocabulary, Boolean> conditions) {
		this.conditions = conditions;
	}

	public Boolean isValidated() {
		return validated;
	}

	public void setValidated(Boolean validated) {
		this.validated = validated;
	}
}
