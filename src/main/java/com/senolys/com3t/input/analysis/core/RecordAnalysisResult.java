package com.senolys.com3t.input.analysis.core;

import java.io.Serializable;

/**
 * Result of a specific algorithm of record metadata analysis
 * @author Joffrey
 *
 */
@SuppressWarnings("serial")
public class RecordAnalysisResult implements Serializable{

	private String title;
	
	private String message;
	
	private int level;

	public RecordAnalysisResult(String title, String message, int level) {
		super();
		this.title = title;
		this.message = message;
		this.level = level;
	}
	
	@Override
	public String toString() {
		return "RecordAnalysisResult [title=" + title + ", message=" + message
				+ ", level=" + level + "]";
	}

	public String getTitle() {
		return title;
	}

	public void setTitle(String title) {
		this.title = title;
	}

	public String getMessage() {
		return message;
	}

	public void setMessage(String message) {
		this.message = message;
	}

	public int getLevel() {
		return level;
	}

	public void setLevel(int level) {
		this.level = level;
	}
	
}
