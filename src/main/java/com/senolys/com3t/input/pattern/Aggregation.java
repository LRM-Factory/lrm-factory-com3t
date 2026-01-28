package com.senolys.com3t.input.pattern;

import com.senolys.com3t.input.analysis.core.RecordAnalysisResult;
import com.senolys.com3t.input.format.Metadata;

@SuppressWarnings("serial")
public class Aggregation extends BiblioPattern {

	public Aggregation() {
		super("AGGREGATION", 1);
	}

	@Override
	public void evaluate(Metadata v, String data) {

	}
	
	@Override
	public RecordAnalysisResult getWarning() {
		
		return new RecordAnalysisResult("Aggregation","",this.getLevel());
		
	}

	

}
