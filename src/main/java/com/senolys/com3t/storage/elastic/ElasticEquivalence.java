package com.senolys.com3t.storage.elastic;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.elasticsearch.annotations.Document;
import org.springframework.data.elasticsearch.annotations.Field;
import org.springframework.data.elasticsearch.annotations.FieldType;

import java.util.Map;

@AllArgsConstructor
@Data
@NoArgsConstructor
@Document(indexName = "equivalence_index", versionType = Document.VersionType.FORCE)
public class ElasticEquivalence {
	@Field(type = FieldType.Keyword)
	private String projectId;

	@Field(type = FieldType.Keyword)
	private String id;

	@Field(type = FieldType.Keyword)
	private String uniqueId;

	@Field(type = FieldType.Keyword)
	private String type;
}
