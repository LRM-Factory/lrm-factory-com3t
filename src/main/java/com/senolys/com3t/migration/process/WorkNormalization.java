package com.senolys.com3t.migration.process;

import java.io.IOException;
import java.util.LinkedList;
import java.util.List;

import com.senolys.com3t.migration.model.out.MigrationEntity;
import com.senolys.com3t.migration.model.out.OntologyVocabulary;

public class WorkNormalization extends Normalizer {

	public WorkNormalization() {
		super(OntologyVocabulary.WORK);
		blockingAttributes.add(OntologyVocabulary.blockingKeyWork.name());
		matchingAttributes.add(OntologyVocabulary.titleOfTheWork.name());
	}

}
