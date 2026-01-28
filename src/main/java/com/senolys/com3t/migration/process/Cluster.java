package com.senolys.com3t.migration.process;

import java.util.ArrayList;
import java.util.List;

public class Cluster {
	
	private List<MigrationRecord> records;

	public Cluster() {
		super();
		this.records = new ArrayList<MigrationRecord>();
	}

	public List<MigrationRecord> getRecords() {
		return records;
	}

	public void setRecords(List<MigrationRecord> records) {
		this.records = records;
	}
}
