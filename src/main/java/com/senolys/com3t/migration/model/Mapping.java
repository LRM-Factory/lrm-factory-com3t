package com.senolys.com3t.migration.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.senolys.com3t.input.view.View;
import com.senolys.com3t.io.MappingRequest;
import com.senolys.com3t.migration.model.out.ModelObject;

@JsonInclude(JsonInclude.Include.NON_DEFAULT)
@JsonPropertyOrder({"identifier", "reference", "modelCase", "view", "object"})
public class Mapping extends PackedObject{

	private ModelCase modelCase;
	
	private String reference;
	
	private View view;
	
	private ModelObject object;
	
	public Mapping(String reference) {
		super();
		this.reference = reference;
		this.setIdentifier(reference);
	}
	
	
	
	public Mapping() {
		super();
	}



	public Mapping(ModelCase modelCase, String reference, View view, ModelObject object) {
		super();
		this.modelCase = modelCase;
		this.reference = reference;
		this.view = view;
		this.object = object;
	}



	@Override
	public String toString() {
		return "Mapping [reference=" + reference + ", view=" + view
				+ ", object=" + object + "]";
	}

	public void computeIdentifier(){
		String id = "";
		if(modelCase != null && view != null && reference != null && object != null){
			id += modelCase.getIdentifier()+view.getIdentifier()+reference+object.getType();
			this.setIdentifier(id);
		}
	}
	
	/**
	 * Same way to compute the identifier but from external string values
	 * @param request
	 * @return
	 */
	public static String computeIdentifier(MappingRequest request){
		
		String identifier = request.getModelCaseIdentifier()+request.getView()+request.getReference()+request.getElement();
		return identifier;
		
	}

	public String getReference() {
		return reference;
	}

	public void setReference(String reference) {
		this.reference = reference;
		computeIdentifier();
	}

	public View getView() {
		return view;
	}

	public void setView(View view) {
		this.view = view;
		computeIdentifier();
	}

	public ModelObject getObject() {
		return object;
	}

	public void setObject(ModelObject object) {
		this.object = object;
		computeIdentifier();
	}

	public ModelCase getModelCase() {
		return modelCase;
	}

	public void setModelCase(ModelCase modelCase) {
		this.modelCase = modelCase;
		computeIdentifier();
	}

}
