package com.senolys.com3t.migration.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.elasticsearch.annotations.*;

import java.util.Objects;

@Document(indexName = "migration_object")
@Data
//@AllArgsConstructor
public class PackedObject {

	@Id
	@Field(type= FieldType.Text)
	private String id;

	@MultiField(
			mainField = @Field(type= FieldType.Text, name = "identifier"),
			otherFields = @InnerField(suffix = "keyword", type = FieldType.Keyword)
	)
	protected String identifier;

	@Field(type= FieldType.Text, name = "name")
	protected String name;

	@Field(type= FieldType.Text, name = "description")
	@JsonIgnore
	protected String description;

	@JsonIgnore
	protected String old_uri;

	@JsonIgnore
	protected String status;

	@JsonIgnore
	protected String subtype;

	@JsonIgnore
	protected String note;


	public PackedObject(String identifier) {
		super();
		this.identifier = identifier;
	}

	public PackedObject() {
		super();
	}

	public PackedObject(PackedObject other) {
		super();
		this.identifier = other.identifier;
		this.name = other.name;
		this.description = other.description;
	}

	public String getIdentifier() {
		return identifier;
	}

	public void setIdentifier(String identifier) {
		this.identifier = identifier;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public boolean equalsByIdentifier(Object obj) {
		if(obj instanceof PackedObject){
			return Objects.equals(identifier, ((PackedObject) obj).identifier);
		}
		return false;
	}
}
