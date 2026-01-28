package com.senolys.com3t.input.analysis.core;

import java.util.HashSet;
import java.util.LinkedList;
import java.util.Set;

public class FieldAnalysisReport {
	
	private String metadata;
	
	private String status;
	
	private String cardinality;
	
	private String amountOfData;
	
	private String mapped = "NOT MAPPED";
	
	private Set<String> codes;
	
	private Set<String> freemeta;
	
	private LinkedList<String> patterns;

	public FieldAnalysisReport() {
		super();
		this.codes = new HashSet<String>();
		this.freemeta = new HashSet<String>();
		this.patterns = new LinkedList<String>();
	}

	public String getMetadata() {
		return metadata;
	}

	public void setMetadata(String metadata) {
		this.metadata = metadata;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public String getCardinality() {
		return cardinality;
	}

	public void setCardinality(String cardinality) {
		this.cardinality = cardinality;
	}

	public String getMapped() {
		return mapped;
	}

	public void setMapped(String mapped) {
		this.mapped = mapped;
	}

	public Set<String> getCodes() {
		return codes;
	}

	public void setCodes(Set<String> codes) {
		this.codes = codes;
	}

	public Set<String> getFreemeta() {
		return freemeta;
	}

	public void setFreemeta(Set<String> freemeta) {
		this.freemeta = freemeta;
	}

	public LinkedList<String> getPatterns() {
		return patterns;
	}

	public void setPatterns(LinkedList<String> patterns) {
		this.patterns = patterns;
	}

	public String getAmountOfData() {
		return amountOfData;
	}

	public void setAmountOfData(String amountOfData) {
		this.amountOfData = amountOfData;
	}

}
