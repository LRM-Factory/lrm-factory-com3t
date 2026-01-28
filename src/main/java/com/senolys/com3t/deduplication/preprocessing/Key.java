package com.senolys.com3t.deduplication.preprocessing;

public class Key {
	
	private String name;
	
	private Boolean activated;

	public Key(String name, Boolean activated) {
		super();
		this.name = name;
		this.activated = activated;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public Boolean getActivated() {
		return activated;
	}

	public void setActivated(Boolean activated) {
		this.activated = activated;
	}

}
