package com.senolys.com3t.input.analysis.model;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import com.google.common.collect.Iterables;
import com.senolys.com3t.storage.elastic.ElasticDatafield;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class Datafield {
	
	private String tag;
	private List<Subfield> subfields;
	
	public Datafield() {
		super();
		this.subfields = new ArrayList<Subfield>();
	}

	public Datafield(ElasticDatafield datafield){
		this.tag = datafield.getTag();
		this.subfields = datafield.getSubfields().stream().map(Subfield::new)
				.sorted(Comparator.comparing(Subfield::getCode)).toList();
	}

	public Subfield getSubfield(String code) {
		for(Subfield subfield : subfields) {
			if(subfield.getCode().equals(code)) {
				return subfield;
			}
		}
		return null;
	}

	public String valueOf(String code) {
		Subfield sf = Iterables.tryFind(subfields, input -> input.getCode().equals(code)).orNull();
		if(sf == null ) return "";
		return sf.getData();
	}
}
