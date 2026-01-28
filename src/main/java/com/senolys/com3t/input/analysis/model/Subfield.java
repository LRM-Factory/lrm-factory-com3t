package com.senolys.com3t.input.analysis.model;

import com.senolys.com3t.storage.elastic.ElasticSubfield;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Subfield {
	
	private String code;
	private String data;

	public Subfield(ElasticSubfield sub){
		this.data = sub.getValue();
		this.code = sub.getCode();
	}
}
