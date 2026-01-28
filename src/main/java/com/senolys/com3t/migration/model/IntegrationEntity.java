package com.senolys.com3t.migration.model;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Entity which is built from external data to create a knowledge base
 * @author Joffrey
 *
 */
public class IntegrationEntity {
	
	@JsonIgnore
	private String source;
	
	@JsonProperty("uri")
	private String identifier;
	
	@JsonIgnore
	private String type;
	
	@JsonIgnore
	private String reference;
	
	private List<IntegrationProperty> properties;
	
	private List<IntegrationRelation> relations;
		
	@JsonIgnore
	private Map<String,IntegrationEntity> sourceExtractedSameAs;

	public IntegrationEntity(String identifier, String source) {
		super();
		this.source = source;
		this.identifier = identifier;
		this.properties = new ArrayList<IntegrationProperty>();
		this.relations = new ArrayList<IntegrationRelation>();
		this.sourceExtractedSameAs = new HashMap<String,IntegrationEntity>();
	}

	/**
	 * Moche..
	 * @return
	 */
	public String label(){
		String label = "";
		if(type.endsWith("Work")){
			label = "Work";
			for (Iterator<IntegrationProperty> iterator = properties.iterator(); iterator.hasNext();) {
				IntegrationProperty prop = iterator.next();
				if(prop.getUri().equals("http://rdaregistry.info/Elements/w/titleOfTheWork")){
					label = prop.getValue();
					break;
				}
			}
				
		}
		else if(type.endsWith("Agent")){
			label = "Agent";
			for (Iterator<IntegrationProperty> iterator = properties.iterator(); iterator.hasNext();) {
				IntegrationProperty prop = iterator.next();
				if(prop.getUri().equals("http://rdaregistry.info/Elements/u/nameOfAgent")){
					label = prop.getValue();
					break;
				}
			}
		}
		else if(type.endsWith("Expression")){
			label = "Expression";
			String language = "";
			String type = "";
			for (Iterator<IntegrationProperty> iterator = properties.iterator(); iterator.hasNext();) {
				IntegrationProperty prop = iterator.next();
				if(prop.getUri().equals("http://rdaregistry.info/Elements/e/languageOfExpression")){
					if(prop.getValue().contains("/")){
						language = prop.getValue().substring(prop.getValue().lastIndexOf("/")+1);
					}else{
						language = prop.getValue();
					}
				}
				if(prop.getUri().equals("http://rdaregistry.info/Elements/u/contentType")){
					if(prop.getValue().contains("/")){
						type = prop.getValue().substring(prop.getValue().lastIndexOf("/")+1);
					}else{
						type = prop.getValue();
					}
				}
			}
			if(!type.equals("") && !language.equals("")){
				label = label.concat(" "+type+" "+language);
			}else if(!type.equals("")){
				label = label.concat(" "+type);
			}else if(!language.equals("")){
				label = label.concat(" "+language);
			}
			
		}
		return label;
	}
	
	@Override
	public String toString() {
		return "IntegrationEntity [source=" + source + ", identifier=" + identifier + ", type=" + type + ", reference="
				+ reference + ", properties=" + properties + ", relations=" + relations + ", sourceExtracted="
				+ sourceExtractedSameAs + "]";
	}

	public String cleanedUri(){
		return identifier.substring(identifier.lastIndexOf("/")+1);
	}

	public String getIdentifier() {
		return identifier;
	}

	public void setIdentifier(String identifier) {
		this.identifier = identifier;
	}

	public String getType() {
		return type;
	}

	public void setType(String type) {
		this.type = type;
	}

	public List<IntegrationProperty> getProperties() {
		return properties;
	}

	public void setProperties(List<IntegrationProperty> properties) {
		this.properties = properties;
	}

	public List<IntegrationRelation> getRelations() {
		return relations;
	}

	public void setRelations(List<IntegrationRelation> relations) {
		this.relations = relations;
	}

	public String getSource() {
		return source;
	}

	public void setSource(String source) {
		this.source = source;
	}

	public String getReference() {
		return reference;
	}

	public void setReference(String reference) {
		this.reference = reference;
	}

	public Map<String, IntegrationEntity> getSourceExtractedSameAs() {
		return sourceExtractedSameAs;
	}

	public void setSourceExtractedSameAs(Map<String, IntegrationEntity> sourceExtractedSameAs) {
		this.sourceExtractedSameAs = sourceExtractedSameAs;
	}

}
