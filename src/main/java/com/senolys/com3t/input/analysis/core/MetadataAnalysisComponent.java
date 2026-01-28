package com.senolys.com3t.input.analysis.core;

import java.io.Serializable;

import com.senolys.com3t.input.format.Metadata;

/**
 * Abstract object to structure any analysis algorithm dedicated to record metadata (of a catalog)
 * @author Joffrey
 *
 */
@SuppressWarnings("serial")
public abstract class MetadataAnalysisComponent implements Serializable{

	private String identifier;
	
	/**
	 * Represents a level of importance of the component
	 */
	private int level;
	
	private String name;

	public MetadataAnalysisComponent(String name, int level) {
		this.name = name;
		this.level = level;
	}
	
	public void evaluate(Metadata v, String data){
		// to be overridden
	}
	
	/**
	 * Method the compute the result of the different evaluation of metadata of a record
	 * @return null if no warning was raised, the warning otherwise
	 */
	public RecordAnalysisResult getWarning() {
		// to be overridden
		return null;
	}

	public String getIdentifier() {
		return identifier;
	}

	public void setIdentifier(String identifier) {
		this.identifier = identifier;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public int getLevel() {
		return level;
	}

	public void setLevel(int level) {
		this.level = level;
	}
}
