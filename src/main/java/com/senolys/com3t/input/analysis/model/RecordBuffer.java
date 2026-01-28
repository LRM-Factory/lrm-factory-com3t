package com.senolys.com3t.input.analysis.model;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RecordBuffer {
	
	private List<DocumentRecord> records;


	public void addRecord(DocumentRecord record){
		records.add(record);
	}
}
