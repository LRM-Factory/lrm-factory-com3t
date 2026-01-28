package com.senolys.com3t.input.pattern;

import com.senolys.com3t.input.analysis.core.RecordAnalysisResult;
import com.senolys.com3t.input.format.Metadata;
import com.senolys.com3t.input.format.MetadataVocabulary;

@SuppressWarnings("serial")
public class Adaptation extends BiblioPattern {
	
	
	private Boolean relatorCode = false;
	private String function = "";

	public Adaptation() {
		super("ADAPTATION", 1);
	}

	@Override
	public void evaluate(Metadata v, String data) {

		evaluateRelatorCode(v, data);
	}
	
	@Override
	public RecordAnalysisResult getWarning() {
		
		String message = null;
		
		if(relatorCode){
			message = "RelatorCode"+function;
		}
		
		if(message != null){
			return new RecordAnalysisResult("Adaptation ",message,this.getLevel());
		}else{
			return null;
		}
	}

	public void evaluateRelatorCode(Metadata v, String data) {
		
		if (!relatorCode
				&& (v.getValue().equals(MetadataVocabulary.SECONDARY_RESP_RELATOR_CODE.name()) || 
						v.getValue().equals(MetadataVocabulary.PRIMARY_RESP_RELATOR_CODE.name()) || 
						v.getValue().equals(MetadataVocabulary.ALTERNATIVE_RESP_RELATOR_CODE.name()) )) {
			if(data.equals("adp") || data.equals("010")){
				function = "Adapter";
				relatorCode = true;
			}else if(data.equals("ant") ||data.equals("100")){
				function = "Antecedent";
				relatorCode = true;
			}
		}
	}

}
