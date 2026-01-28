package com.senolys.com3t.migration.model.system;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.List;

@JsonInclude(JsonInclude.Include.NON_DEFAULT)
public class CaseModelDTO {
	
	List<CaseBuilderDTO> builders;

	public CaseModelDTO(List<CaseBuilderDTO> builders) {
		super();
		this.builders = builders;
	}

	public CaseModelDTO() {
		super();
	}

	public List<CaseBuilderDTO> getBuilders() {
		return builders;
	}

	public void setBuilders(List<CaseBuilderDTO> builders) {
		this.builders = builders;
	}

	
}
