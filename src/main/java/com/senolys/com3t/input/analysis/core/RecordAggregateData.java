package com.senolys.com3t.input.analysis.core;

import java.io.Serializable;
import java.util.Iterator;

import com.senolys.com3t.input.format.Metadata;

/**
 * Aggregated data about a single record of a catalog
 * @author Joffrey
 *
 */
@SuppressWarnings("serial")
public class RecordAggregateData implements Serializable{
	
	private String id;
	
	private Integer level;
	
	private RecordAnalysisRepository repository;

	public RecordAggregateData(String id) {
		super();
		this.id = id;
		this.repository = new RecordAnalysisRepository();
	}
	
	public void evaluate(Metadata v, String data){
		for (Iterator<MetadataAnalysisComponent> iterator = repository.getComponants().iterator(); iterator.hasNext();) {
			MetadataAnalysisComponent componant = iterator.next();
			componant.evaluate(v,data);
		}
	}

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public RecordAnalysisRepository getRepository() {
		return repository;
	}

	public void setRepository(RecordAnalysisRepository repository) {
		this.repository = repository;
	}

	public Integer getLevel() {
		return level;
	}

	public void setLevel(Integer level) {
		this.level = level;
	}

	
}

