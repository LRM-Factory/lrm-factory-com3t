package com.senolys.com3t.migration.model.out;

import com.senolys.com3t.input.format.MetadataVocabulary;
import com.senolys.com3t.migration.model.Mapping;
import com.senolys.com3t.migration.model.ModelCase;
import com.senolys.com3t.model.dto.Outcoming;

import java.util.HashMap;

public class MainElements {
	private final Outcoming outcoming;

	public MainElements(Outcoming outcoming) {
		this.outcoming = outcoming;
	}

	public Mapping work(ModelCasePojoBuilder mcb, ModelCase c, String name){

		MigrationEntity me = outcoming.entity(OntologyVocabulary.WORK.name());
		Mapping m1 = new Mapping(name);
		m1.setObject(me);
		m1.setView(mcb.getIndexedViews().get(MetadataVocabulary.TITLE_PROPER.name()));
		m1.setModelCase(c);
		return m1;
	}
	
	public Mapping manifestation(ModelCasePojoBuilder mcb, ModelCase c, String name){
		
		MigrationEntity me = outcoming.entity(OntologyVocabulary.MANIFESTATION.name());
		Mapping m1 = new Mapping(name);
		m1.setObject(me);
		m1.setView(mcb.getIndexedViews().get(MetadataVocabulary.TITLE_PROPER.name()));
		m1.setModelCase(c);
		return m1;
	}
	
	public Mapping expression(ModelCasePojoBuilder mcb, ModelCase c, String name){
		
		MigrationEntity me = outcoming.entity(OntologyVocabulary.EXPRESSION.name());
		Mapping m1 = new Mapping(name);
		m1.setObject(me);
		m1.setView(mcb.getIndexedViews().get(MetadataVocabulary.TITLE_PROPER.name()));
		m1.setModelCase(c);
		return m1;
	}


}
