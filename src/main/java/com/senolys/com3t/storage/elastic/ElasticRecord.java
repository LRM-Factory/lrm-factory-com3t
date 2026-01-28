package com.senolys.com3t.storage.elastic;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.elasticsearch.annotations.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Document(indexName = "elasticrecordindex", versionType = Document.VersionType.FORCE)
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ElasticRecord {

	@Id
	@Field(type = FieldType.Text)
	private String id;

	@Field(type = FieldType.Text, name = "recordid")
	private String recordId;

	@MultiField(
			mainField = @Field(type = FieldType.Text, fielddata = true),
			otherFields = {
					@InnerField(suffix = "keyword", type = FieldType.Keyword)
			}
	)
	private String project;

	@Field(type = FieldType.Text, name = "title")
	private String title;

	@Field(type = FieldType.Nested)
	private List<ElasticDatafield> datafields = new ArrayList<>();

	@Field(type = FieldType.Text, name = "search_field")
	private String searchField;

	public Optional<String> getFirstPropertyValue(String uri) {
		String[] split = uri.split("\\$");
		String tag = split[0];
		String code = split[1];

		for (ElasticDatafield df : datafields) {
			if (df.getTag().equals(tag) && df.hasSubfield(code)) {
				return Optional.of(df.getSubfield(code));
			}
		}
		return Optional.empty();
	}
}

