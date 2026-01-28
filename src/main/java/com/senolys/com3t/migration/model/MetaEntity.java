package com.senolys.com3t.migration.model;

import java.util.ArrayList;
import java.util.List;

/**
 * A meta entity described in a pattern
 * @author Joffrey
 *
 */
public class MetaEntity extends MetaElement{
	
	private String reference;
	
	private List<MetaProperty> properties;
	
	private String instanceUri;
	
	public MetaEntity(String type) {
		super(type);
		properties = new ArrayList<MetaProperty>();
	}
	
	@Override
	public String toString() {
		return "MetaEntity "+instanceUri+" [type=" + this.getType() + ", reference=" + reference + ", properties=" + properties + ", mappings=" + getMappings() + "]";
	}

	public String getReference() {
		return reference;
	}

	public void setReference(String reference) {
		this.reference = reference;
	}

	public List<MetaProperty> getProperties() {
		return properties;
	}

	public void setProperties(List<MetaProperty> properties) {
		this.properties = properties;
	}

	public String getInstanceUri() {
		return instanceUri;
	}

	public void setInstanceUri(String instanceUri) {
		this.instanceUri = instanceUri;
	}
}
