package com.senolys.com3t.storage.elastic;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.elasticsearch.annotations.Field;
import org.springframework.data.elasticsearch.annotations.FieldType;
import org.springframework.data.elasticsearch.annotations.InnerField;
import org.springframework.data.elasticsearch.annotations.MultiField;

import java.util.ArrayList;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ElasticDatafield {
	@Field(type = FieldType.Keyword)
	private String tag;

	@Field(type= FieldType.Nested)
	private List<ElasticSubfield> subfields = new ArrayList<>();


	public boolean hasSubfield(String tag) {
		for (ElasticSubfield subfield : subfields) {
			if(subfield.getCode().equals(tag)){
				return true;
			}
		}
		return false;
	}

	public String getSubfield(String tag) {
		assert hasSubfield(tag);
		for (ElasticSubfield subfield : subfields) {
			if(subfield.getCode().equals(tag)){
				return subfield.getValue();
			}
		}
		return "";
	}
}
