package com.senolys.com3t.input.format;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@JsonInclude(JsonInclude.Include.NON_DEFAULT)
@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonPropertyOrder({"code", "value"})
public class ReplaceValue {

	@JsonProperty("code")
	private String code;
	@JsonProperty("value")
	private String value;
}
