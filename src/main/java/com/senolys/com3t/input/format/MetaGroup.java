package com.senolys.com3t.input.format;

import java.util.HashMap;
import java.util.LinkedList;
import java.util.Map;

/**
 * A MetaGroup gathers several Metadata which belong to the same element (at a higher semantic level).
 * Used in case of Cardinality Multiple. Each MetaGroup should leads to distinct entities with its own properties.
 * @author Joffrey
 *
 */
public class MetaGroup {
	
	private Integer identifier;

	private Map<Metadata, LinkedList<String>> data;
	
	@Override
	public String toString() {
		return "MetaGroup [identifier=" + identifier + ", data=" + data + "]";
	}

	public MetaGroup(Integer i) {
		super();
		identifier = i;
		data = new HashMap<Metadata, LinkedList<String>>();
	}

	public Map<Metadata, LinkedList<String>> getData() {
		return data;
	}

	public void setData(Map<Metadata, LinkedList<String>> data) {
		this.data = data;
	}

	public Integer getIdentifier() {
		return identifier;
	}

	public void setIdentifier(Integer identifier) {
		this.identifier = identifier;
	}
}
