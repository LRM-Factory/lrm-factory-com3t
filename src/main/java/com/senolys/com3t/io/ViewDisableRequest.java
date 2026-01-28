package com.senolys.com3t.io;

public class ViewDisableRequest {

	private String identifier;

	public ViewDisableRequest(String identifier) {
		super();
		this.identifier = identifier;
	}

	public ViewDisableRequest() {
		super();
	}

	public String getIdentifier() {
		return identifier;
	}

	public void setIdentifier(String identifier) {
		this.identifier = identifier;
	}
	
}
