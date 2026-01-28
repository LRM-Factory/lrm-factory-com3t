package com.senolys.com3t.migration.model;

public class IntegrationProperty {
	
	private String uri;
	
	private String value;

	public IntegrationProperty(String uri, String value) {
		super();
		this.uri = uri;
		this.value = value;
	}
	
	@Override
	public String toString() {
		return "IntegrationProperty [" + uri + " :: " + value + "]";
	}
	
	public String cleanedUri(){
		return uri.substring(uri.lastIndexOf("/")+1);
	}

	public String getUri() {
		return uri;
	}

	public void setUri(String uri) {
		this.uri = uri;
	}

	public String getValue() {
		return value;
	}

	public void setValue(String value) {
		this.value = value;
	}
}
