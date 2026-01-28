package com.senolys.com3t.migration.model.condition;

import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.senolys.com3t.input.analysis.function.Function;
import com.senolys.com3t.input.view.View;
import com.senolys.com3t.io.ConditionRequest;
import com.senolys.com3t.migration.model.ModelCase;
import com.senolys.com3t.migration.model.PackedObject;

@JsonInclude(JsonInclude.Include.NON_DEFAULT)
@JsonPropertyOrder({"identifier", "group", "modelCase", "view", "operator", "test"})
public class Condition extends PackedObject{
	
	private ModelCase modelCase;
	
	private View view;
	
	private Function operator;
	
	private Function test;
	
	private String group = UUID.randomUUID().toString();
	
	/**
	 * Way to compute a condition identifier
	 */
	public void computeIdentifier(){
		String id = "";
		if(modelCase != null && operator != null && test != null && view != null && group != null){
			id += modelCase.getIdentifier()+operator.getIdentifier()+test.getIdentifier()+view.getIdentifier()+ group;
			this.setIdentifier(id);
		}
	}
	
	/**
	 * Same way to compute the identifier but from external string values
	 * @param request
	 * @return
	 */
	public static String computeIdentifier(ConditionRequest request){
		
		String identifier = request.getModelCaseIdentifier()+request.getOperator()+request.getTest()+request.getView()+request.getGroup();
		return identifier;
		
	}
	
	@JsonIgnore
	public boolean isComplete(){
		return view != null && operator != null && test != null && modelCase != null && group != null;
	}

	@Override
	public String toString() {
		return "Condition [modelCase=" + modelCase + ", view=" + view
				+ ", operator=" + operator + ", test=" + test + "]";
	}

	public View getView() {
		return view;
	}

	public void setView(View view) {
		this.view = view;
		computeIdentifier();
	}

	public Function getOperator() {
		return operator;
	}

	public void setOperator(Function operator) {
		this.operator = operator;
		computeIdentifier();
	}

	public Function getTest() {
		return test;
	}

	public void setTest(Function test) {
		this.test = test;
		computeIdentifier();
	}

	public ModelCase getModelCase() {
		return modelCase;
	}

	public void setModelCase(ModelCase modelCase) {
		this.modelCase = modelCase;
		computeIdentifier();
	}

	public String getGroup() {
		return group;
	}

	public void setGroup(String group) {
		this.group = group;
	}
}
