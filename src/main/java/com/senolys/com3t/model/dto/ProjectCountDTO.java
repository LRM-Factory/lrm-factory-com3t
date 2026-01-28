package com.senolys.com3t.model.dto;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Data
@JsonPropertyOrder({"projectId", "recordsCount"})
public class ProjectCountDTO {
	private String projectId;
	private long recordsCount;
}
