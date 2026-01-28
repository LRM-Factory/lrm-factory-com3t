package com.senolys.com3t.io;

public class MappingDisableRequest {
	
	private String modelCaseIdentifier;
	
	private String identifier;

	public MappingDisableRequest(String modelCaseIdentifier, String identifier) {
		super();
		this.modelCaseIdentifier = modelCaseIdentifier;
		this.identifier = identifier;
	}

	public MappingDisableRequest() {
		super();
	}

	public String getModelCaseIdentifier() {
		return modelCaseIdentifier;
	}

	public void setModelCaseIdentifier(String modelCaseIdentifier) {
		this.modelCaseIdentifier = modelCaseIdentifier;
	}

	public String getIdentifier() {
		return identifier;
	}

	public void setIdentifier(String identifier) {
		this.identifier = identifier;
	}
}
