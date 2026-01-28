package com.senolys.com3t.input.specific;

import java.util.*;
import java.util.Map.Entry;

import com.senolys.com3t.input.format.MGVocabulary;
import com.senolys.com3t.input.format.MetaGroup;
import com.senolys.com3t.input.format.Metadata;
import com.senolys.com3t.input.format.MetadataRepository;
import com.senolys.com3t.input.format.MetadataVocabulary;


public class SpecificMetadataImpl implements SpecificMetadata{
		
	private String title = null;
	
	private LinkedList<String> authors = new LinkedList<>();
	
	private String lang = null;
	
	private String genre = null;
	
	public static List<Metadata> getExtendedMetadata(){
		final List<Metadata> meta = new ArrayList<>();
		meta.add(new Metadata(MGVocabulary.PUBLICATION.name(),SpecificExtendedVocabulary.WORK_KEY.name(), "200$7",false));
		meta.add(new Metadata(MGVocabulary.PUBLICATION.name(),SpecificExtendedVocabulary.EXPRESSION_KEY.name(), "200$8",false));
		return meta;
	}
	
	@Override
    public List<MetaGroup> getExtendedMG(){
		
		final List<MetaGroup> extendedMG = new ArrayList<>();
		String workKey = title;
		String expressionKey = "";
		
		for (final String string : authors) {
			final String autKey = string;
			workKey = workKey + autKey;
		}
		
		expressionKey = workKey;
		
		if(lang != null){
			expressionKey = expressionKey + lang;
		}
		
		if(genre != null){
			expressionKey = expressionKey + genre;
		}
		
		//System.out.println("Work key: "+workKey);
		//System.out.println("Expression key: "+expressionKey);
		
		int i = 10000;
		for(final Metadata meta : getExtendedMetadata()){
			final MetaGroup tmg = new MetaGroup(i);
			if(meta.getValue().equals(SpecificExtendedVocabulary.WORK_KEY.name())){
				tmg.getData().put(meta,new LinkedList<>(Collections.singletonList(workKey)));
			}
			else if(meta.getValue().equals(SpecificExtendedVocabulary.EXPRESSION_KEY.name())){
				tmg.getData().put(meta,new LinkedList<>(Collections.singletonList(expressionKey)));
			}
			extendedMG.add(tmg);
			i++;
		}
		
		return extendedMG;
	}
	
	/**
	 * Specific Metadata, here, are dedicated to hold the deduplication keys
	 */
	@Override
    public void evaluate(final MetaGroup m, final MetadataRepository mRepo){
		
		String lastName = null;
		String firstName = null;
		//String date = null;
		Boolean foundPersonName = false;
		Boolean foundPersonIdentifier = false;
		
		for (final Entry<Metadata, LinkedList<String>> entry : m.getData().entrySet()) {
			final Metadata metadata = entry.getKey();
			final LinkedList<String> data = entry.getValue();
		    // ...
			
			if(metadata.getValue().equals(MetadataVocabulary.TITLE_PROPER.toString()) && title == null){
				title = data.get(0);
			}
			else if(metadata.getValue().equals(MetadataVocabulary.PRIMARY_RESP_IDENTIFIER.toString())){
				foundPersonIdentifier = true;
			}
			else if(metadata.getValue().equals(MetadataVocabulary.PRIMARY_RESP_NAME.toString())){
				lastName = data.get(0);
				foundPersonName = true;
			}
			else if(metadata.getValue().equals(MetadataVocabulary.PRIMARY_RESP_NAME_OTHER_PART.toString())){
				firstName = data.get(0);
			}
			/*else if(metadata.getValue().equals(MetadataVocabulary.PRIMARY_RESP_DATES.toString())){
				date = data.get(0);
			}*/
			else if(metadata.getValue().equals(MetadataVocabulary.LANGUAGE_OF_THE_RESOURCE.toString()) && lang == null){
				lang = data.get(0);
			}
			else if(metadata.getValue().equals(MetadataVocabulary.SUBJECT_FORM_NAME.toString()) && genre == null){
				genre = data.get(0);
			}
		}
		
		String key = null;
		if(lastName != null && firstName != null){
			key = firstName+" "+lastName;
		}else if(lastName != null){
			key = lastName;
		}
		else if(firstName != null){
			key = firstName;
		}
		
		/*if(date != null){
			key = key + date;
		}*/
		
		if(key != null){
			
			// Remove any punctuation
			key = key.replaceAll("[^a-zA-Z ]", "").toLowerCase();
			
			if(key.contains("(") && key.contains(")")){
				key = key.substring(0,key.indexOf("(")-1);
			}
			if(key.contains("[") && key.contains("]")){
				key = key.substring(0,key.indexOf("[")-1);
			}
			
			authors.add(key);
			
			// If the identifier of the agent doesn't exists we create it
			if(!foundPersonIdentifier && foundPersonName){
				final Metadata newIdPersonmeta = new Metadata(MetadataVocabulary.PRIMARY_RESP_IDENTIFIER.name(),MetadataVocabulary.PRIMARY_RESP_IDENTIFIER.name(), "700$3",false);
				m.getData().put(newIdPersonmeta, new LinkedList<String>());
				m.getData().get(newIdPersonmeta).add(key);
			}
		}
	}

	public String getTitle() {
		return title;
	}

	public void setTitle(final String title) {
		this.title = title;
	}

	public LinkedList<String> getAuthors() {
		return authors;
	}

	public void setAuthors(final LinkedList<String> authors) {
		this.authors = authors;
	}

	public String getLang() {
		return lang;
	}

	public void setLang(final String lang) {
		this.lang = lang;
	}

	public String getGenre() {
		return genre;
	}

	public void setGenre(final String genre) {
		this.genre = genre;
	}

}
