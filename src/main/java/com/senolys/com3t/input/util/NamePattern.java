package com.senolys.com3t.input.util;

public class NamePattern {
	
	private String description;
	
	private String pattern;
	
	private Integer frequency = 0;

	public NamePattern(String pattern, String description, Integer frequency) {
		super();
		this.pattern = pattern;
		this.description = description;
		this.frequency = frequency;
	}

	@Override
	public String toString() {
		return "NamePattern [description=" + description + ", pattern="
				+ pattern + ", frequency=" + frequency + "]";
	}



	public String getPattern() {
		return pattern;
	}

	public void setPattern(String pattern) {
		this.pattern = pattern;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public Integer getFrequency() {
		return frequency;
	}

	public void setFrequency(Integer frequency) {
		this.frequency = frequency;
	}
}
