package com.senolys.com3t.io;

public class CaseRequest {
	
	private String reference;
	
	private String parent;

	private String operator;

	private String test;

	private String view;

	public CaseRequest(String reference, String parent,
			String operator, String test, String view) {
		super();
		this.reference = reference;
		this.parent = parent;
		this.operator = operator;
		this.test = test;
		this.view = view;
	}

	public CaseRequest() {
		
	}
	
	@Override
	public String toString() {
		return "CaseRequest [reference=" + reference + ", parent=" + parent
				+ ", operator=" + operator + ", test=" + test + ", view="
				+ view + "]";
	}

	public String getReference() {
		return reference;
	}

	public void setReference(String reference) {
		this.reference = reference;
	}

	public String getParent() {
		return parent;
	}

	public void setParent(String parent) {
		this.parent = parent;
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
}
