package com.senolys.com3t.input.format;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;


@JsonInclude(JsonInclude.Include.NON_DEFAULT)
@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonPropertyOrder({"metadata", "map"})
public class ReplaceMap {

	@JsonProperty("metadata")
	private Metadata metadata;

	@JsonProperty("map")
	private List<ReplaceValue> map;

	/**
	 * Get a replacing value based on the value
	 * @param code
	 * @return
	 */
	public String getReplacingValue(String code){
		for (ReplaceValue replaceValue : map) {
			if(replaceValue.getCode().equals(code)){
				return replaceValue.getValue();
			}
		}
		return code;
	}

}


