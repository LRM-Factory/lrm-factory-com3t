package com.senolys.com3t.input.analysis.core;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import com.senolys.com3t.input.analysis.model.CardinalityVocabulary;
import com.senolys.com3t.input.analysis.model.Data;
import com.senolys.com3t.input.format.Metadata;
import com.senolys.com3t.input.format.MetadataRepository;

/**
 * Aggregated data about a single field of a catalog
 * @author Joffrey
 *
 */
public class FieldAggregateData {
	
	private Metadata metadata;
	
	private CardinalityVocabulary cardinality;
	
	private List<Data> datas;
	
	private List<FieldAnalysisComponent> analyzers;
	
	private FieldAnalysisReport report;

	public FieldAggregateData(Metadata metadata,MetadataRepository marcModel) {
		super();
		this.metadata = metadata;
		this.datas = new ArrayList<Data>();
		this.cardinality = CardinalityVocabulary.SINGLE;
		this.report = new FieldAnalysisReport();
		initialization(marcModel);
	}
	
	public void initialization(MetadataRepository marcModel){
		FieldAnalysisRepository repo = new FieldAnalysisRepository(marcModel);
		analyzers = repo.getAnalyzers(metadata);
	}

	public void addData(String value, String origin){
		this.datas.add(new Data(value,origin));
	}
	
	public boolean exists(String s){
		for (Iterator<Data> iterator = datas.iterator(); iterator.hasNext();) {
			Data data = iterator.next();
			if(data.getValue().contains(s)){
				return true;
			}
		}
		return false;
	}

	@Override
	public String toString() {
		return "FieldAnalysisData [metadata=" + metadata + "]";
	}

	public Metadata getMetadata() {
		return metadata;
	}

	public void setMetadata(Metadata metadata) {
		this.metadata = metadata;
	}

	public List<Data> getDatas() {
		return datas;
	}

	public void setDatas(List<Data> datas) {
		this.datas = datas;
	}

	public CardinalityVocabulary getCardinality() {
		return cardinality;
	}

	public void setCardinality(CardinalityVocabulary cardinality) {
		this.cardinality = cardinality;
	}

	public List<FieldAnalysisComponent> getAnalyzers() {
		return analyzers;
	}

	public void setAnalyzers(List<FieldAnalysisComponent> analyzers) {
		this.analyzers = analyzers;
	}

	public FieldAnalysisReport getReport() {
		return report;
	}

	public void setReport(FieldAnalysisReport report) {
		this.report = report;
	}
}
