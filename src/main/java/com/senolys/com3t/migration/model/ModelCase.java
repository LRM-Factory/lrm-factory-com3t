package com.senolys.com3t.migration.model;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.senolys.com3t.migration.model.condition.Condition;

@JsonInclude(JsonInclude.Include.NON_DEFAULT)
@JsonPropertyOrder({"identifier", "uuid", "type", "mappings", "conditions", "childs"})
public class ModelCase extends PackedObject {

	private String uuid;

	private ModelCaseType type;

	private List<Mapping> mappings = new ArrayList<>();

	private List<Condition> conditions = new ArrayList<>();

	private List<ModelCase> childs = new ArrayList<>();

	public ModelCase() {
		super();
		this.uuid = UUID.randomUUID().toString();
		this.mappings = new ArrayList<Mapping>();
		this.conditions = new ArrayList<Condition>();
		this.childs = new ArrayList<ModelCase>();
	}

	public ModelCase(ModelCaseType type) {
		super();
		this.uuid = UUID.randomUUID().toString();
		this.type = type;
		this.mappings = new ArrayList<Mapping>();
		this.conditions = new ArrayList<Condition>();
		this.childs = new ArrayList<ModelCase>();
	}

	public ModelCase(String identifier) {
		super(identifier);
	}

	public ModelCase(String identifier, String uuid, ModelCaseType type, List<Mapping> mappings,
			List<Condition> conditions, List<ModelCase> childs) {
		super(identifier);
		this.uuid = uuid;
		this.type = type;
		this.mappings = mappings;
		this.conditions = conditions;
		this.childs = childs;
	}

	public static ModelCaseType buildTypeFromName(String name) {
		switch (name) {
			case "SYSTEM":
				return ModelCaseType.SYSTEM;
			case "CUSTOM":
				return ModelCaseType.CUSTOM;
			default:
				return null;
		}
	}

	@Override
	public String toString() {
		return "ModelCase [" + getIdentifier() + "]";
	}

	public List<Mapping> getMappings() {
		return mappings;
	}

	public void setMappings(List<Mapping> mappings) {
		this.mappings = mappings;
	}

	public List<Condition> getConditions() {
		return conditions;
	}

	public void setConditions(List<Condition> conditions) {
		this.conditions = conditions;
	}

	public List<ModelCase> getChilds() {
		return childs;
	}

	public void setChilds(List<ModelCase> childs) {
		this.childs = childs;
	}

	public ModelCaseType getType() {
		return type;
	}

	public void setType(ModelCaseType type) {
		this.type = type;
	}

	public String getUuid() {
		return uuid;
	}

	public void setUuid(String uuid) {
		this.uuid = uuid;
	}

}
