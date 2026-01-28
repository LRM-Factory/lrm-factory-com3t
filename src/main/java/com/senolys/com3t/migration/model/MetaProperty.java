package com.senolys.com3t.migration.model;

/**
 * A meta property described in a party
 * @author Joffrey
 *
 */
public class MetaProperty extends MetaElement{
		
	private String domain;
	
	private String range;
	
	private IntegrationProperty property;
	
	private IntegrationRelation relation;
	
	private Boolean isImplicit = false;
	
	private Boolean isReversed = false;

	public MetaProperty(String type, String domain, String range) {
		super(type);
		this.domain = domain;
		this.range = range;
	}

	@Override
	public String toString() {
		return "MetaProperty [domain=" + domain + ", range=" + range + ", property=" + property + ", relation="
				+ relation + ", isImplicit=" + isImplicit + ", isReversed=" + isReversed + ", mappings="
				+ getMappings() + "]";
	}







	public String getDomain() {
		return domain;
	}

	public void setDomain(String domain) {
		this.domain = domain;
	}

	public String getRange() {
		return range;
	}

	public void setRange(String range) {
		this.range = range;
	}

	public IntegrationProperty getProperty() {
		return property;
	}

	public void setProperty(IntegrationProperty property) {
		this.property = property;
	}

	public IntegrationRelation getRelation() {
		return relation;
	}

	public void setRelation(IntegrationRelation relation) {
		this.relation = relation;
	}
	
	public Boolean getIsReversed() {
		return isReversed;
	}

	public void setIsReversed(Boolean isReversed) {
		this.isReversed = isReversed;
	}

	public Boolean getIsImplicit() {
		return isImplicit;
	}

	public void setIsImplicit(Boolean isImplicit) {
		this.isImplicit = isImplicit;
	}

}
