package com.senolys.com3t.input.analysis.function.view;

import com.senolys.com3t.input.analysis.function.Function;

public class ValueList extends Function{

	public final static String name = "VALUELIST";

	public ValueList() {
		super(name);
	}

	public ValueList(String data) {
		super(name,data);
	}

	@Override
	public String toString() {
		return "ValueList Function [list=" + getData() + "]";
	}
	
}
