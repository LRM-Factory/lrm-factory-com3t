package com.senolys.com3t.migration.model;

import java.util.ArrayList;
import java.util.List;

/**
 * A piece of knowledge described in a graph paradigm. The tool should not deal directly with Pattern but with FragmentPattern to make the enrichment.
 * @see com.syrtis.integration.model.FragmentPattern
 * @author Joffrey
 *
 */
public class Pattern {
	
	private String identifier;
	
	private List<MetaEntity> metaEntities;
	
	private List<Pattern> nextPatterns;
	
	private List<FragmentPattern> fragments;
		
	public Pattern(String identifier) {
		super();
		this.identifier = identifier;
		this.nextPatterns = new ArrayList<Pattern>();
		this.fragments = new ArrayList<FragmentPattern>();
		this.metaEntities = new ArrayList<MetaEntity>();
	}
	
	public List<FragmentPattern> getFragments() {
		return fragments;
	}

	public void setFragments(List<FragmentPattern> fragments) {
		this.fragments = fragments;
	}
	

	@Override
	public String toString() {
		return "Detailed Pattern [identifier=" + identifier + ", metaEntities=" + metaEntities + ", nextPatterns=" + nextPatterns
				+ ", fragments=" + fragments + "]\n";
	}

	public String getIdentifier() {
		return identifier;
	}

	public void setIdentifier(String identifier) {
		this.identifier = identifier;
	}

	public List<Pattern> getNextPatterns() {
		return nextPatterns;
	}

	public void setNextPatterns(List<Pattern> nextPatterns) {
		this.nextPatterns = nextPatterns;
	}
	
	public List<MetaEntity> getMetaEntities() {
		return metaEntities;
	}

	public void setMetaEntities(List<MetaEntity> metaEntities) {
		this.metaEntities = metaEntities;
	}
}
