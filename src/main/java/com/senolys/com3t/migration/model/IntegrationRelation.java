package com.senolys.com3t.migration.model;

public class IntegrationRelation {
	
	private String uri;
	
	private IntegrationEntity target;

	public IntegrationRelation(String uri, IntegrationEntity target) {
		super();
		this.uri = uri;
		this.target = target;
	}

	@Override
	public String toString() {
		return "IntegrationRelation [uri=" + uri + ", target=" + target + "]";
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

	public IntegrationEntity getTarget() {
		return target;
	}

	public void setTarget(IntegrationEntity target) {
		this.target = target;
	}

}
