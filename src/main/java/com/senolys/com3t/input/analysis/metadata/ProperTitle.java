package com.senolys.com3t.input.analysis.metadata;

import com.senolys.com3t.input.format.MetadataVocabulary;

@SuppressWarnings("serial")
public class ProperTitle extends Requirement{
	
	private final static String SEMANTIC = "TITLE_PROPER";
	
	public ProperTitle() {
		super(SEMANTIC,2);
		this.initialization();
	}

	private void initialization(){
		this.setDescription("The title proper of the main title statement in a record");
		RequirementRule r1 = new RequirementRule();
		r1.addAcceptedMetadata(MetadataVocabulary.TITLE_PROPER);
		this.addRule(r1);
	}
}
