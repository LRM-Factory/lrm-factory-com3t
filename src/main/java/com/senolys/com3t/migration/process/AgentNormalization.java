package com.senolys.com3t.migration.process;

import com.senolys.com3t.migration.model.out.OntologyVocabulary;

public class AgentNormalization extends Normalizer{

	public AgentNormalization(){
		super(OntologyVocabulary.AGENT);
		blockingAttributes.add(OntologyVocabulary.firstname.name());
		matchingAttributes.add(OntologyVocabulary.nameOfTheAgent.name());
		matchingAttributes.add(OntologyVocabulary.identifierForTheAgent.name());
	}
}
