package com.senolys.com3t.migration.model;

/**
 * We consider as a fragment pattern a sub-graph of a pattern where only one meta-relationship is described
 * A Fragment Pattern should be used to prepare queries to the different sources
 * @author Joffrey
 *
 */
public class FragmentPattern {
	
	private MetaEntity source;
	
	private MetaProperty predicate;
	
	private MetaEntity object;
	
	public FragmentPattern() {
		
	}

	public FragmentPattern(MetaEntity source, MetaProperty predicate, MetaEntity object) {
		super();
		this.source = source;
		this.predicate = predicate;
		this.object = object;
	}
	
	@Override
	public String toString() {
		return "FragmentPattern ["+source + " " + predicate + " " + object + "]";
	}

	public MetaEntity getSource() {
		return source;
	}

	public void setSource(MetaEntity source) {
		this.source = source;
	}

	public MetaProperty getPredicate() {
		return predicate;
	}

	public void setPredicate(MetaProperty predicate) {
		this.predicate = predicate;
	}

	public MetaEntity getObject() {
		return object;
	}

	public void setObject(MetaEntity object) {
		this.object = object;
	}

}
