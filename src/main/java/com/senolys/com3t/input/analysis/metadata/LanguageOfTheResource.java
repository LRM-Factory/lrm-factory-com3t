package com.senolys.com3t.input.analysis.metadata;

import com.senolys.com3t.input.format.MetadataVocabulary;

@SuppressWarnings("serial")
public class LanguageOfTheResource extends Requirement{
	
	private final static String SEMANTIC = "LANGUAGE";
	
	public LanguageOfTheResource() {
		super(SEMANTIC,1);
		this.initialization();
	}
	
	private void initialization(){
		this.setDescription("Language of the resource");
		RequirementRule r1 = new RequirementRule();
		r1.addAcceptedMetadata(MetadataVocabulary.LANGUAGE_OF_THE_RESOURCE);
		r1.addAcceptedMetadata(MetadataVocabulary.LANGUAGE_OF_INTERMEDIATE_TEXT);
		r1.addAcceptedMetadata(MetadataVocabulary.CATALOGUER_TRANSLATED_TITLE);
		this.addRule(r1);
	}

}
