package com.senolys.com3t.input.analysis.metadata;

import com.senolys.com3t.input.format.MetadataVocabulary;

@SuppressWarnings("serial")
public class PublicationDate extends Requirement{
	
	private final static String SEMANTIC = "DATE_OF_PUBLICATION";
	
	public PublicationDate() {
		super(SEMANTIC,1);
		this.initialization();
	}
	
	private void initialization(){
		this.setDescription("Records without 214$d or 210$d");
		RequirementRule r1 = new RequirementRule();
		r1.addAcceptedMetadata(MetadataVocabulary.DATE_OF_PUBLICATION);
		r1.addAcceptedMetadata(MetadataVocabulary.DATE_OF_PUBLICATION_OLD);
		r1.addAcceptedMetadata(MetadataVocabulary.UNIFORM_TITLE_DATE_OF_PUBLICATION);
		this.addRule(r1);
	}

}
