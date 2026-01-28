package com.senolys.com3t.migration.process;

import java.io.IOException;
import java.util.LinkedList;
import java.util.List;

import com.senolys.com3t.migration.model.out.MigrationEntity;
import com.senolys.com3t.migration.model.out.OntologyVocabulary;

public class PlaceNormalization extends Normalizer{
	public PlaceNormalization() {
		super(OntologyVocabulary.PLACE);
		blockingAttributes.add(OntologyVocabulary.blockingKeyPlace.name());
		matchingAttributes.add(OntologyVocabulary.nameOfAPlace.name());
	}
}
