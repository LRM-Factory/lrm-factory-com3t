package com.senolys.com3t.migration.model.v4;

import java.util.stream.Stream;

import com.senolys.com3t.migration.model.Version;

public class ModelVersionV4 extends Version {
	
	public final static String version = "V4-05-2017";
	
	@Override
	public String[] entities() {
	    return Stream.of(EntityModelVocabulary.values()).map(EntityModelVocabulary::name).toArray(String[]::new);
	}
	
	@Override
	public String[] relationships() {
	    return Stream.of(RelationshipModelVocabulary.values()).map(RelationshipModelVocabulary::name).toArray(String[]::new);
	}

	@Override
	public String getVersion() {
		return version;
	}

}
