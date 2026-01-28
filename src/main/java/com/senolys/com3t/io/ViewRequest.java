package com.senolys.com3t.io;

public class ViewRequest {

	private String metadata;
	
	private String function;
	
	private String data;

	public ViewRequest(String metadata, String function, String data) {
		super();
		this.metadata = metadata;
		this.function = function;
		this.data = data;
	}

	public ViewRequest() {
		super();
	}

	public String getMetadata() {
		return metadata;
	}

	public void setMetadata(String metadata) {
		this.metadata = metadata;
	}

	public String getFunction() {
		return function;
	}

	public void setFunction(String function) {
		this.function = function;
	}

	public String getData() {
		return data;
	}

	public void setData(String data) {
		this.data = data;
	}
}
