package com.senolys.com3t.io;

public class ExplorationRequest {
	
	private String source;
	
	private String title;
	
	private String creator;
	
	public ExplorationRequest() {
		super();
	}

	public ExplorationRequest(String source, String title, String creator) {
		super();
		this.source = source;
		this.title = title;
		this.creator = creator;
	}

	@Override
	public String toString() {
		return "ExplorationRequest [source=" + source + ", title=" + title + ", creator=" + creator + "]";
	}

	public String getSource() {
		return source;
	}

	public void setSource(String source) {
		this.source = source;
	}

	public String getTitle() {
		return title;
	}

	public void setTitle(String title) {
		this.title = title;
	}

	public String getCreator() {
		return creator;
	}

	public void setCreator(String creator) {
		this.creator = creator;
	}
}
