package com.senolys.com3t.input.analysis.metadata;

import com.senolys.com3t.input.format.MetadataVocabulary;

@SuppressWarnings("serial")
public class RecordID extends Requirement{
	
	private final static String SEMANTIC = "RECORD_ID";
	
	public RecordID() {
		super(SEMANTIC,1);
		this.initialization();
	}
	
	private void initialization(){
		this.setDescription("The records that have no identifier");
		RequirementRule r1 = new RequirementRule();
		r1.addAcceptedMetadata(MetadataVocabulary.CONTROL_IDENTIFIER);
		r1.addAcceptedMetadata(MetadataVocabulary.CONTROL_LINK);
		r1.addAcceptedMetadata(MetadataVocabulary.LOCAL_IDENTIFIER);
		r1.addAcceptedMetadata(MetadataVocabulary.OTHER_CONTROL_NUMBER);
		r1.addAcceptedMetadata(MetadataVocabulary.ISBN);
		r1.addAcceptedMetadata(MetadataVocabulary.EAN);
		r1.addAcceptedMetadata(MetadataVocabulary.RESSOURCE_IDENTIFIER_NATIONAL_LIBRARY);
		this.addRule(r1);
	}

}
