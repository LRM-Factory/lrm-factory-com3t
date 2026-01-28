package com.senolys.com3t.io;

public class ConditionDisableRequest {
	
	private String modelCaseIdentifier;

	private String identifier;

	public ConditionDisableRequest() {
		super();
	}

	public ConditionDisableRequest(String modelCaseIdentifier, String identifier) {
		super();
		this.modelCaseIdentifier = modelCaseIdentifier;
		this.identifier = identifier;
	}

	public String getIdentifier() {
		return identifier;
	}

	public void setIdentifier(String identifier) {
		this.identifier = identifier;
	}

	public String getModelCaseIdentifier() {
		return modelCaseIdentifier;
	}

	public void setModelCaseIdentifier(String modelCaseIdentifier) {
		this.modelCaseIdentifier = modelCaseIdentifier;
	}
}
