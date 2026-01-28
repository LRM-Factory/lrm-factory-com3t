package com.senolys.com3t.migration.model.system;

import com.senolys.com3t.migration.model.ModelCase;
import com.senolys.com3t.migration.model.Project;
import com.senolys.com3t.migration.model.out.ModelCasePojoBuilder;

import lombok.Data;

@Data
public class CaseBuilderElement {

	public void manageViews(ModelCasePojoBuilder mcb, Project project){
		// to be overridden
	}
	
	public void manageConditions(ModelCasePojoBuilder mcb, ModelCase mcase){
		// to be overridden
	}
	
	public void manageMappings(ModelCasePojoBuilder mcb, ModelCase mcase){
		// to be overridden
	}
}
