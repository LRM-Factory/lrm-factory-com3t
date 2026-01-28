package com.senolys.com3t.model.dto;


import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@NoArgsConstructor
@AllArgsConstructor
@Data
@JsonPropertyOrder({"modelCaseId", "recordIds"})
public class ModelCaseRecordExampleDTO {

	private String modelCaseId;
	private List<String> recordIds;
}
