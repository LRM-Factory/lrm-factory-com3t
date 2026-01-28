package com.senolys.com3t.migration.model.operator;

import com.senolys.com3t.input.analysis.function.Function;

public class Operator extends Function{

	public Operator(String name) {
		super(name);
	}
	
	public Operator(String name, String data) {
		super(name,data);
	}
	
	public Boolean evaluateResult(Boolean info){
		// to be overridden
		return info;
	}
	
	@Override
	public String toString() {
		return this.getIdentifier();
	}
}
