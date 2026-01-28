package com.senolys.com3t.input.analysis.core;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

@JsonPropertyOrder({"identifier", "type", "title", "name", "value", "level", "description"})
@JsonInclude(JsonInclude.Include.NON_NULL)
public class Statistics {
	
	private String identifier;
	
	private StatisticsVocabulary type;
	
	private String title = "";

	private String name = "";
	
	private String value = "";
	
	private String level = "info";
	
	private String description = "";
	
	@Override
	public String toString() {
		return "Statistics [identifier=" + identifier + ", value=" + value + "]";
	}

	public Statistics(StatisticsVocabulary type) {
		super();
		this.type = type;
	}

	public Statistics(Builder builder) {
		this.identifier = builder.identifier;
		this.type = builder.type;
		this.title = builder.title;
		this.name = builder.name;
		this.value = builder.value;
		this.level = builder.level;
		this.description = builder.description;
	}

	public StatisticsVocabulary getType() {
		return type;
	}

	public void setType(StatisticsVocabulary type) {
		this.type = type;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getValue() {
		return value;
	}

	public void setValue(String value) {
		this.value = value;
	}
	
	public String getIdentifier() {
		return identifier;
	}

	public void setIdentifier(String identifier) {
		this.identifier = identifier;
	}

	public String getLevel() {
		return level;
	}

	public void setLevel(String level) {
		this.level = level;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public String getTitle() {
		return title;
	}

	public void setTitle(String title) {
		this.title = title;
	}

	public static class Builder{
		private String identifier;
		private StatisticsVocabulary type;
		private String title = "";
		private String name = "";
		private String value = "";
		private String level = "info";
		private String description = "";
		
		public Builder identifier(String identifier){
			this.identifier = identifier;
			return this;
		}
		
		public Builder type(StatisticsVocabulary type){
			this.type = type;
			return this;
		}
		
		public Builder title(String title){
			this.title = title;
			return this;
		}
		
		public Builder name(String name){
			this.name = name;
			return this;
		}
		
		public Builder value(String value){
			this.value = value;
			return this;
		}
		
		public Builder level(String level){
			this.level = level;
			return this;
		}
		
		public Builder description(String description){
			this.description = description;
			return this;
		}
		
		public Statistics build(){
			return new Statistics(this);
		}
	}
}
