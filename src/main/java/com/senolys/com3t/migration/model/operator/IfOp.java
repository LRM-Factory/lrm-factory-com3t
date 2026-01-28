package com.senolys.com3t.migration.model.operator;


public class IfOp extends Operator{
	
	public final static String name = "IF";

	public IfOp() {
		super(name);
	}

	public IfOp(String data) {
		super(name,data);
	}
	
	@Override
	public Boolean evaluateResult(Boolean info){
		return info;
	}
}
