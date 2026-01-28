package com.senolys.com3t.io;

public class ConditionRequest {

	private String modelCaseIdentifier;

	private String operator;

	private String test;

	private String view;
	
	private String group;

	public ConditionRequest(String modelCase, String operator, String test,
			String view, String group) {
		super();
		this.modelCaseIdentifier = modelCase;
		this.operator = operator;
		this.test = test;
		this.view = view;
		this.group = group;
	}

	public ConditionRequest() {
		super();
	}

	@Override
	public String toString() {
		return "ConditionRequest [modelCaseIdentifier=" + modelCaseIdentifier
				+ ", operator=" + operator + ", test=" + test + ", view="
				+ view + ", group=" + group + "]";
	}

	public String getModelCaseIdentifier() {
		return modelCaseIdentifier;
	}

	public void setModelCaseIdentifier(String modelCaseIdentifier) {
		this.modelCaseIdentifier = modelCaseIdentifier;
	}

	public String getOperator() {
		return operator;
	}

	public void setOperator(String operator) {
		this.operator = operator;
	}

	public String getTest() {
		return test;
	}

	public void setTest(String test) {
		this.test = test;
	}

	public String getView() {
		return view;
	}

	public void setView(String view) {
		this.view = view;
	}

	public String getGroup() {
		return group;
	}

	public void setGroup(String group) {
		this.group = group;
	}
}
