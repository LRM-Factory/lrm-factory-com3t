package com.senolys.com3t.input.format;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Objects;

@JsonInclude(JsonInclude.Include.NON_DEFAULT)
@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonPropertyOrder({"metagroup", "value", "code", "multiple", "ignore"})
public class Metadata {

	@JsonProperty("metagroup")
	private String metaGroup;

	@JsonProperty("value")
	private String value;

	@JsonProperty("code")
	private String code;

	@JsonProperty("multiple")
	private Boolean multiple = false;

	@JsonProperty("ignore")
	private Boolean isIgnorable = false;


	public Metadata(String metaGroup, String value, String code, Boolean multiple) {
		this.metaGroup = metaGroup;
		this.value = value;
		this.code = code;
		this.multiple = multiple;
	}

	@Override
	public boolean equals(Object o) {
		if (this == o) return true;
		if (o == null || getClass() != o.getClass()) return false;
		Metadata metadata = (Metadata) o;
		return Objects.equals(metaGroup, metadata.metaGroup) && Objects.equals(value, metadata.value) && Objects.equals(code, metadata.code) && Objects.equals(multiple, metadata.multiple);
	}

	@Override
	public int hashCode() {
		return Objects.hash(metaGroup, value, code, multiple);
	}

	public boolean isIgnorable(){ return isIgnorable;}
}

