package com.senolys.com3t.migration.model.vlist;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ValueList {

	private String name;
	
	private Map<String,List<String>> values;

	public ValueList(String reference) {
		super();
		this.name = reference;
		this.values = new HashMap<String, List<String>>();
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public Map<String, List<String>> getValues() {
		return values;
	}

	public void setValues(Map<String, List<String>> values) {
		this.values = values;
	}
}
