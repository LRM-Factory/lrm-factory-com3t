package com.senolys.com3t.input.analysis.model;

/**
 * An instance with its origin
 * @author Joffrey
 *
 */
public class Data {
	
	private String value;
	
	private String recordID;

	public Data(String value, String recordID) {
		super();
		this.value = value;
		this.recordID = recordID;
	}

	public String getValue() {
		return value;
	}

	public void setValue(String value) {
		this.value = value;
	}

	public String getRecordID() {
		return recordID;
	}

	public void setRecordID(String recordID) {
		this.recordID = recordID;
	}
}
