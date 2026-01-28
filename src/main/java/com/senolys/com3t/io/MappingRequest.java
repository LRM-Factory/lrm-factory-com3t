package com.senolys.com3t.io;

public class MappingRequest {

	private String modelCaseIdentifier;

	private String view;
	
	private String reference;

	private String element;

	public MappingRequest(String modelCaseIdentifier, String view,
			String reference, String element) {
		super();
		this.modelCaseIdentifier = modelCaseIdentifier;
		this.view = view;
		this.reference = reference;
		this.element = element;
	}

	@Override
	public String toString() {
		return "MappingRequest [modelCaseIdentifier=" + modelCaseIdentifier
				+ ", view=" + view + ", reference=" + reference + ", element="
				+ element + "]";
	}

	public MappingRequest() {
		super();
	}

	public String getModelCaseIdentifier() {
		return modelCaseIdentifier;
	}

	public void setModelCaseIdentifier(String modelCaseIdentifier) {
		this.modelCaseIdentifier = modelCaseIdentifier;
	}

	public String getView() {
		return view;
	}

	public void setView(String view) {
		this.view = view;
	}

	public String getReference() {
		return reference;
	}

	public void setReference(String reference) {
		this.reference = reference;
	}

	public String getElement() {
		return element;
	}

	public void setElement(String element) {
		this.element = element;
	}
}
