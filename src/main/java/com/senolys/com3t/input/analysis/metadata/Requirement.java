package com.senolys.com3t.input.analysis.metadata;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import com.senolys.com3t.input.analysis.core.MetadataAnalysisComponent;
import com.senolys.com3t.input.analysis.core.RecordAnalysisResult;
import com.senolys.com3t.input.format.Metadata;
import com.senolys.com3t.input.format.MetadataVocabulary;

@SuppressWarnings("serial")
public class Requirement extends MetadataAnalysisComponent implements Serializable{
	
	private String semantic;

	private List<RequirementRule> rules;
	
	private Boolean notSatisfied = false;
	
	private String description = "";
	
	public Requirement(String name, int level) {
		super(name,level);
		this.semantic = name;
		this.rules = new ArrayList<RequirementRule>();
	}
	
	public void addRule(RequirementRule r){
		this.rules.add(r);
	}
	
	@Override
	public void evaluate(Metadata m, String data){
		for (Iterator<RequirementRule> iterator = rules.iterator(); iterator.hasNext();) {
			RequirementRule rule = iterator.next();
			Boolean found = false;
			for (Iterator<Map.Entry<MetadataVocabulary, Boolean>> it = rule.getConditions().entrySet()
					.iterator(); it.hasNext();) {
				Map.Entry<MetadataVocabulary, Boolean> entry = it.next();
				MetadataVocabulary key = entry.getKey();
				Boolean value = entry.getValue();
				if(!value){
					if(m.getValue().equals(key.name())){
						rule.getConditions().put(key,true);
						found = true;
						break;
					}
				}
			}
			if(!found){
				for (Iterator<Map.Entry<MetadataVocabulary, Boolean>> it = rule.getAccepted().entrySet()
						.iterator(); it.hasNext();) {
					Map.Entry<MetadataVocabulary, Boolean> entry = it.next();
					MetadataVocabulary key = entry.getKey();
					Boolean value = entry.getValue();
					if(!value){
						if(m.getValue().equals(key.name())){
							rule.getAccepted().put(key,true);
							break;
						}
					}
				}
			}
		}
	}
	
	/**
	 * Method that check if its rules are validated. If not, it returns a warning message. If ok, null is returned.
	 */
	@Override
	public RecordAnalysisResult getWarning(){
		Boolean globalConditionValidation = false;
		for (Iterator<RequirementRule> iterator = rules.iterator(); iterator.hasNext();) {
			RequirementRule rule = iterator.next();
			Boolean conditionValidated = true;
			// We check first of the condition necessary for the validation are validated
			for (Iterator<Map.Entry<MetadataVocabulary, Boolean>> it = rule.getConditions().entrySet()
					.iterator(); it.hasNext();) {
				Map.Entry<MetadataVocabulary, Boolean> entry = it.next();
				Boolean value = entry.getValue();
				if(!value){
					conditionValidated = false;
					break;
				}
			}
			if(conditionValidated){
				// the conditions are validated, let's check of at least one accepted metadata is validated.
				// it means that the expected field/pattern has been found
				globalConditionValidation = true;
				for (Iterator<Map.Entry<MetadataVocabulary, Boolean>> it = rule.getAccepted()
						.entrySet().iterator(); it.hasNext();) {
					Map.Entry<MetadataVocabulary, Boolean> entry = it.next();
					Boolean value = entry.getValue();
					if(value){
						return null;
					}
				}
			}
		}
		if(globalConditionValidation){
			// Means that a least one rule had all conditions validated
			this.setNotSatisfied(true);
			return new RecordAnalysisResult("MISSING",semantic,this.getLevel());
		}else{
			return null;
		}
	}

	public List<RequirementRule> getRules() {
		return rules;
	}

	public void setRules(List<RequirementRule> rules) {
		this.rules = rules;
	}

	public void setSemantic(String semantic) {
		this.semantic = semantic;
	}

	public Boolean getNotSatisfied() {
		return notSatisfied;
	}

	public void setNotSatisfied(Boolean notSatisfied) {
		this.notSatisfied = notSatisfied;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}
}
