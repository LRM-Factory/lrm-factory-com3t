package com.senolys.com3t.migration.model;

public abstract class Version {
	
	public String getVersion() {
		return "GENERIC";
	}
	
	public String[] entities() {
	    return null;
	}
	
	public String[] relationships() {
	    return null;
	}

}
