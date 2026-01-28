package com.senolys.com3t.input.pattern;

import com.senolys.com3t.input.analysis.core.MetadataAnalysisComponent;
import com.senolys.com3t.input.format.Metadata;

@SuppressWarnings("serial")
public class BiblioPattern extends MetadataAnalysisComponent{
	
	private Boolean completed = false;
	
	private String description = "";

	public BiblioPattern(String name, int level) {
		super(name, level);
	}
	
	@Override
	public void evaluate(Metadata v, String data){
		// to be overridden
	}

	public Boolean isCompleted() {
		return completed;
	}

	public void setCompleted(Boolean completed) {
		this.completed = completed;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public Boolean getCompleted() {
		return completed;
	}
	
	
}
