package com.senolys.com3t.input.analysis.metadata;

import com.senolys.com3t.input.format.MetadataVocabulary;

@SuppressWarnings("serial")
public class RelatorCode extends Requirement{
	
	private final static String SEMANTIC = "RELATOR_CODE";
	
	public RelatorCode() {
		super(SEMANTIC,2);
		this.initialization();
	}
	
	private void initialization(){
		this.setDescription("The records that have authoritie(s) without relator code");
		RequirementRule r1 = new RequirementRule();
		r1.addAcceptedMetadata(MetadataVocabulary.PRIMARY_RESP_RELATOR_CODE);
		r1.addAcceptedMetadata(MetadataVocabulary.CORPORATE_PRIMARY_RESP_RELATOR_CODE);
		this.addRule(r1);
	}

}
