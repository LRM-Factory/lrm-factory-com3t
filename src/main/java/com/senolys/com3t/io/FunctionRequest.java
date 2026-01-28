package com.senolys.com3t.io;

public class FunctionRequest {
	
	private String view;
	
	private String function;
	
	private String data;

	public FunctionRequest(String view, String function, String data) {
		super();
		this.view = view;
		this.function = function;
		this.data = data;
	}

	public FunctionRequest() {
		super();
	}

	public String getView() {
		return view;
	}

	public void setView(String view) {
		this.view = view;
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
