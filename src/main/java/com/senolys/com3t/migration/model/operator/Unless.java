package com.senolys.com3t.migration.model.operator;


public class Unless extends Operator{
	
	public final static String name = "UNLESS";

	public Unless() {
		super(name);
	}

	public Unless(String data) {
		super(name,data);
	}
	
	@Override
	public Boolean evaluateResult(Boolean info){
		return !info.equals(true);
	}
}
