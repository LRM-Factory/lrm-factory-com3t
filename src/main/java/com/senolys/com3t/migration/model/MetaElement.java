package com.senolys.com3t.migration.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Element which is described in a pattern. Can be an entity, an attribute or a relationship
 * @author Joffrey
 *
 */
public class MetaElement {
	
	private List<Mapping> mappings;
	
	private String type;

	public MetaElement(String type) {
		super();
		this.type = type;
		this.mappings = new ArrayList<Mapping>();
	}

	public String getType() {
		return type;
	}

	public void setType(String type) {
		this.type = type;
	}

	public List<Mapping> getMappings() {
		return mappings;
	}

	public void setMappings(List<Mapping> mappings) {
		this.mappings = mappings;
	}
}
