package com.senolys.com3t.model.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.senolys.com3t.input.analysis.core.Statistics;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;


@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonPropertyOrder({"METADATA_STATISTICS","PATTERN_STATISTICS", "REQUIREMENT_STATISTICS"})
public class AnalysisDTO {

	@JsonProperty("METADATA_STATISTICS")
	private List<Statistics>METADATA_STATISTICS = new ArrayList<>();

	@JsonProperty("PATTERN_STATISTICS")
	private List<Statistics>PATTERN_STATISTICS = new ArrayList<>();

	@JsonProperty("REQUIREMENT_STATISTICS")
	private List<Statistics> REQUIREMENT_STATISTICS = new ArrayList<>();

}
