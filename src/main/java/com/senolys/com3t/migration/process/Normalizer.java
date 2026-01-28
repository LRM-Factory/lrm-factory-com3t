package com.senolys.com3t.migration.process;

import com.senolys.com3t.migration.model.out.MigrationEntity;
import com.senolys.com3t.migration.model.out.OntologyVocabulary;
import lombok.Getter;

import java.io.IOException;
import java.util.LinkedList;
import java.util.List;

public abstract class Normalizer {
	protected Normalization normalizer = new Normalization();

	protected OntologyVocabulary type;

	@Getter
	protected LinkedList<String> blockingAttributes = new LinkedList<>();
	protected LinkedList<String> matchingAttributes = new LinkedList<>();

	public Normalizer(OntologyVocabulary type) {
		this.type = type;
	}

	public List<GroupOfEquivalence> normalize(List<MigrationEntity> entities){
		try {
			normalizer.process(type.name(), entities,
					blockingAttributes, matchingAttributes, false);
		} catch (IOException e) {
			e.printStackTrace();
		}
		return normalizer.getGroups();
	}

}
