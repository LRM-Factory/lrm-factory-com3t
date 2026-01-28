package com.senolys.com3t.migration.model;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import com.senolys.com3t.deduplication.model.Dataset;
import com.senolys.com3t.deduplication.model.Entity;

public class ExtractedDataset extends Dataset{
	
	private List<IntegrationEntity> extractedEntities;
	
	public ExtractedDataset(List<IntegrationEntity> extractedEntities) {
		super();
		this.extractedEntities = extractedEntities;
	}
	
	public ExtractedDataset() {
		super();
		this.extractedEntities = new ArrayList<IntegrationEntity>();
	}
	
	

	@Override
	public String toString() {
		return "ExtractedDataset [" + extractedEntities + "]";
	}

	@Override
	/**
	 * TODO Experimental for rda:Work only
	 * The blocking attributes should then come from real attributes
	 */
	public void initialize() throws IOException {
		
		// add a custom blocking attribute
		this.getBlockingAttrs().add("system/blocking");
		
		// add a custom matching attribute
		this.getMatchingAttrs().add("system/matching");
		
		for (Iterator<IntegrationEntity> iterator1 = extractedEntities.iterator(); iterator1.hasNext();) {
			IntegrationEntity currentExtractedEntity = iterator1.next();
			
			System.out.println("Initialize: "+currentExtractedEntity.getIdentifier());
			
			Boolean okTitle = false;
			Boolean okAuthor = false;
			
			Entity dedupEntity = new Entity();
			dedupEntity.setName(currentExtractedEntity.getIdentifier());
			dedupEntity.setKey(currentExtractedEntity.getIdentifier());
			
			String blockingKey = "";
			String matchingKey = "";
			
			// Moche
			for (Iterator<IntegrationProperty> iterator = currentExtractedEntity.getProperties().iterator(); iterator.hasNext();) {
				IntegrationProperty property = iterator.next();
				if(property.getUri().equals("http://rdaregistry.info/Elements/w/titleOfTheWork") && property.getValue() != null){
					blockingKey = getMainTerm(property.getValue());
					matchingKey = clean(property.getValue());
					okTitle = true;
					break;
				}
			}
			
			// Moche
			for (Iterator<IntegrationRelation> iterator = currentExtractedEntity.getRelations().iterator(); iterator.hasNext();) {
				IntegrationRelation relation = iterator.next();
				for (Iterator<IntegrationProperty> iterator2 = relation.getTarget().getProperties().iterator(); iterator2.hasNext();) {
					IntegrationProperty property = iterator2.next();
					if(property.getUri().equals("http://rdaregistry.info/Elements/u/nameOfAgent")){
						matchingKey = matchingKey+" "+property.getValue();
						okAuthor = true;
						break;
					}else if(property.getUri().equals("http://rdaregistry.info/Elements/u/identifierForTheAgent")){
						matchingKey = matchingKey+" "+property.getValue();
						okAuthor = true;
						break;
					}
				}
			}
			
			if(okTitle && okAuthor){
				dedupEntity.setBlockingKey(blockingKey);
				dedupEntity.getMatchingKeys().add(matchingKey);
				
				System.out.println("## Entity : "+dedupEntity);
				System.out.println("- Blocking : "+blockingKey);
				System.out.println("- Matching : "+matchingKey);
				
				
				this.getData().add(dedupEntity);
			}else{
				//System.out.println("Issue with Entity : "+dedupEntity);
				//System.out.println("- Blocking : "+blockingKey);
				//System.out.println("- Matching : "+matchingKey);
			}
		}
	}
	
	private String getMainTerm(String s){
		String[] words = s.split("\\W+");
		String save = s;
		if(words != null && words.length > 0){
			save = words[0];
		}
		int max = 0;
		for(int i = 0; i< words.length; i++){
			if(words[i].length() > max){
				max = words[i].length();
				save = words[i];
			}
		}
		return save;
	}
	
	public String clean(String dirty) {
		if (dirty != null) {
			char[] charfield = dirty.toCharArray();
			String clean = "";
			for (int i = 0; i < charfield.length; i++) {
                if (Character.isLetter(charfield[i]) || Character.isDigit(charfield[i]) || Character.isWhitespace(charfield[i])) {
                	clean += charfield[i];
                }
			}
			if(clean.length() > 0){
				return clean;
			}else{
				return dirty;
			}
		} else
			return null;
	}

	public List<IntegrationEntity> getExtractedEntities() {
		return extractedEntities;
	}

	public void setExtractedEntities(List<IntegrationEntity> extractedEntities) {
		this.extractedEntities = extractedEntities;
	}

}
