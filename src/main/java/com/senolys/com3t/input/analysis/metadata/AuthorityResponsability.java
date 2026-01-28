package com.senolys.com3t.input.analysis.metadata;

import com.senolys.com3t.input.format.MetadataVocabulary;

@SuppressWarnings("serial")
public class AuthorityResponsability extends Requirement{
	
	private final static String SEMANTIC = "AUTHORITY_RESPONSABILITY";
	
	public AuthorityResponsability() {
		super(SEMANTIC,3);
		this.initialization();
	}
	
	private void initialization(){
		this.setDescription("Records without 700/710");
		RequirementRule r1 = new RequirementRule();
		r1.addAcceptedMetadata(MetadataVocabulary.PRIMARY_RESP_IDENTIFIER);
		r1.addAcceptedMetadata(MetadataVocabulary.PRIMARY_RESP_NAME);
		r1.addAcceptedMetadata(MetadataVocabulary.PRIMARY_RESP_NAME_OTHER_PART);
		r1.addAcceptedMetadata(MetadataVocabulary.PRIMARY_RESP_RELATOR_CODE);
		r1.addAcceptedMetadata(MetadataVocabulary.CORPORATE_PRIMARY_RESP_IDENTIFIER);
		r1.addAcceptedMetadata(MetadataVocabulary.CORPORATE_PRIMARY_RESP_NAME);
		r1.addAcceptedMetadata(MetadataVocabulary.CORPORATE_PRIMARY_RESP_NAME_OTHER_PART);
		r1.addAcceptedMetadata(MetadataVocabulary.CORPORATE_PRIMARY_RESP_RELATOR_CODE);
		this.addRule(r1);
	}
}
