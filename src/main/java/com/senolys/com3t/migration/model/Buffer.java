package com.senolys.com3t.migration.model;

import org.marc4j.marc.Record;

import java.util.ArrayList;
import java.util.List;

public class Buffer {

	private List<Record> records;

	public Buffer() {
		super();
		this.records = new ArrayList<>();
	}

	public List<Record> getRecords() {
		return records;
	}

	public void setRecords(List<Record> records) {
		this.records = records;
	}
}