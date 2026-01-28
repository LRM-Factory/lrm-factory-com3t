package com.senolys.com3t.io;

public class OpenProjectRequest {
	
	private String identifier;

	public OpenProjectRequest(String identifier) {
		super();
		this.identifier = identifier;
	}

	public OpenProjectRequest() {
		super();
	}

	public String getIdentifier() {
		return identifier;
	}

	public void setIdentifier(String identifier) {
		this.identifier = identifier;
	}
}
