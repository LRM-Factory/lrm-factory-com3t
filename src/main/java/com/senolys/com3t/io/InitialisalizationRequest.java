package com.senolys.com3t.io;

public class InitialisalizationRequest {
	
	private String isNew; 
	
	private String modelVersion;
	
	public InitialisalizationRequest(){
		
	}

	public String getModelVersion() {
		return modelVersion;
	}

	public void setModelVersion(String modelVersion) {
		this.modelVersion = modelVersion;
	}

	public String getIsNew() {
		return isNew;
	}

	public void setIsNew(String isNew) {
		this.isNew = isNew;
	}
}
