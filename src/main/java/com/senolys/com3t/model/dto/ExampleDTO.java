package com.senolys.com3t.model.dto;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@JsonPropertyOrder({"title", "description", "identifiers"})
public class ExampleDTO {

	private String title;
	private String description;
	private List<String> identifiers;

}
