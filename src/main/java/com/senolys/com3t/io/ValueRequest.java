package com.senolys.com3t.io;

public class ValueRequest {
	
	private String list;
	
	private String key;
	
	private String value;

	public ValueRequest(String list, String key, String value) {
		super();
		this.list = list;
		this.key = key;
		this.value = value;
	}

	public ValueRequest() {
		super();
	}

	public String getList() {
		return list;
	}

	public void setList(String list) {
		this.list = list;
	}

	public String getKey() {
		return key;
	}

	public void setKey(String key) {
		this.key = key;
	}

	public String getValue() {
		return value;
	}

	public void setValue(String value) {
		this.value = value;
	}
	
}
