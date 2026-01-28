package com.senolys.com3t.migration.process;

import java.util.Map;

import com.senolys.com3t.storage.elastic.ElasticRecord;

/**
 * An object to hold a suitable representation of the entities generated during the migration. Can be used to build specific displays
 * @author Joffrey
 *
 */
public class MigrationResult {

	private Map<String,ElasticRecord> works;
	
	private Map<String,ElasticRecord> creators;

	public MigrationResult() {
		super();
	}

	public MigrationResult(Map<String, ElasticRecord> works, Map<String, ElasticRecord> creators) {
		super();
		this.works = works;
		this.creators = creators;
	}

	public Map<String, ElasticRecord> getWorks() {
		return works;
	}

	public void setWorks(Map<String, ElasticRecord> works) {
		this.works = works;
	}

	public Map<String, ElasticRecord> getCreators() {
		return creators;
	}

	public void setCreators(Map<String, ElasticRecord> creators) {
		this.creators = creators;
	}
	
}
