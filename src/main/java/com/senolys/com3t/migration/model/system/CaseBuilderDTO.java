package com.senolys.com3t.migration.model.system;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.senolys.com3t.migration.model.out.ModelCasePojoBuilder;
import lombok.Getter;

@Getter
@JsonInclude(JsonInclude.Include.NON_DEFAULT)
@JsonPropertyOrder({"reference", "parent", "builder"})
public class CaseBuilderDTO {
	
	private String reference;
	
	private String parent;
	
	private ModelCasePojoBuilder builder;

	public CaseBuilderDTO(String reference, String parent, ModelCasePojoBuilder builder) {
		super();
		this.reference = reference;
		this.parent = parent;
		this.builder = builder;
	}

	public CaseBuilderDTO() {
		super();
	}

	public void setReference(String reference) {
		this.reference = reference;
	}

	public void setParent(String parent) {
		this.parent = parent;
	}

	public void setBuilder(ModelCasePojoBuilder builder) {
		this.builder = builder;
	}

}
