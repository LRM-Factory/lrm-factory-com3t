package com.senolys.com3t.input.analysis.core;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import com.senolys.com3t.input.view.View;

import lombok.Data;

/**
 * Abstract object to structure any analysis algorithm dedicated to fields (of a catalog)
 * @author Joffrey
 *
 */
@SuppressWarnings("serial")
@Data
public abstract class FieldAnalysisComponent implements Serializable{

	private String identifier;
	
	/**
	 * Represents a level of importance of the component
	 */
	private int level;
	
	private String name;

	public FieldAnalysisComponent(String name, int level) {
		this.name = name;
		this.level = level;
	}
	
	public List<View> evaluate(FieldAggregateData field){
		// to be overridden
		return new ArrayList<View>();
	}
	
	/**
	 * Method the compute the result of the different evaluation of metadata of a record
	 * @return null if no warning was raised, the warning otherwise
	 */
	public RecordAnalysisResult getWarning() {
		// to be overridden
		return null;
	}
}
