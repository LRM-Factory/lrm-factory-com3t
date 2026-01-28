package com.senolys.com3t.io;

public class SelectEnrichmentRequest {
	
	/**
	 * Uri of the (frbr) entity selected for enrichment
	 */
	private String uri;
	
	private String newTitle;

	public SelectEnrichmentRequest() {
		super();
	}

	public SelectEnrichmentRequest(String uri) {
		super();
		this.uri = uri;
	}

	public String getUri() {
		return uri;
	}

	public void setUri(String uri) {
		this.uri = uri;
	}

	public String getNewTitle() {
		return newTitle;
	}

	public void setNewTitle(String newTitle) {
		this.newTitle = newTitle;
	}
}
