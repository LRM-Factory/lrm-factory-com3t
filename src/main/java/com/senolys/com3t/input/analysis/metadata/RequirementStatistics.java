package com.senolys.com3t.input.analysis.metadata;

public class RequirementStatistics {
	
private String identifier;
	
	private String description = "";
	
	private Integer frequency = 0;

	public RequirementStatistics(String identifier) {
		super();
		this.identifier = identifier;
	}

	public String getIdentifier() {
		return identifier;
	}

	public void setIdentifier(String identifier) {
		this.identifier = identifier;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public Integer getFrequency() {
		return frequency;
	}

	public void setFrequency(Integer frequency) {
		this.frequency = frequency;
	}

}
