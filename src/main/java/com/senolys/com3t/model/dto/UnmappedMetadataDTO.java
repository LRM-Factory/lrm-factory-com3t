package com.senolys.com3t.model.dto;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.HashSet;
import java.util.Set;


@Data
@AllArgsConstructor
@JsonPropertyOrder({"name", "code", "count", "examples"})
public class UnmappedMetadataDTO {
	private String name;
	private String code;
	private int count;
	private Set<IdValueDTO> examples;

	public UnmappedMetadataDTO(String name, String code) {
		this.name = name;
		this.code = code;
		this.count = 0;
		examples = new HashSet<>();
	}

	/**
	 * Add a value with its record ID to the examples list within the limit of 100 examples
	 * @param id
	 * @param value
	 */
	public void addExample(String id, String value) {
		if (examples.size() <= 100) {
			examples.add(new IdValueDTO(id, value));
		}
		count++;
	}

}
