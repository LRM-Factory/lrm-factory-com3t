package com.senolys.com3t.storage.elastic;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.elasticsearch.annotations.Field;
import org.springframework.data.elasticsearch.annotations.FieldType;
import org.springframework.data.elasticsearch.annotations.InnerField;
import org.springframework.data.elasticsearch.annotations.MultiField;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ElasticSubfield {

	@Field(type = FieldType.Keyword)
	private String code;

	@MultiField(
			mainField = @Field(type= FieldType.Text, fielddata = true),
			otherFields = {
					@InnerField(suffix = "verbatim", type = FieldType.Keyword)
			}
	)
	private String value;
}
