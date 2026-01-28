package com.senolys.com3t.model.dto;

import com.senolys.com3t.input.analysis.model.Datafield;
import com.senolys.com3t.storage.elastic.ElasticRecord;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RecordDTO {
	private String id;
	private String recordId;
	private String project;

	private String title;
	private String author;
	private String pubDate;

	private List<Datafield> datafields = new ArrayList<>();

	public static RecordDTO of(ElasticRecord record){
		RecordDTO ret = new RecordDTO();
		ret.id = record.getId();
		ret.recordId = record.getRecordId();
		ret.project = record.getProject();
		ret.title = record.getTitle();
		ret.author = record.getFirstPropertyValue("200$f").orElse("");
		ret.pubDate = record.getFirstPropertyValue("210$d").orElse("");
		ret.datafields = record.getDatafields().stream()
				.map(Datafield::new)
				.sorted(Comparator.comparing(Datafield::getTag))
				.toList();
		return ret;
	}
}
