package com.senolys.com3t.model.dto;

import com.senolys.com3t.storage.elastic.ElasticRecord;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RecordSearchDTO {
	private String id;
	private String recordId;
	private String project;

	private String title;
	private String author;
	private String pubDate;


	public static RecordSearchDTO of(ElasticRecord record){
		RecordSearchDTO ret = new RecordSearchDTO();
		ret.id = record.getId();
		ret.recordId = record.getRecordId();
		ret.project = record.getProject();
		ret.title = record.getTitle();
		ret.author = record.getFirstPropertyValue("200$f").orElse("");
		ret.pubDate = record.getFirstPropertyValue("210$d").orElse("");
		return ret;
	}
}
