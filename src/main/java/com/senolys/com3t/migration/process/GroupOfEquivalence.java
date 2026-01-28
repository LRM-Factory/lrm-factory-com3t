package com.senolys.com3t.migration.process;

import java.util.HashSet;
import java.util.Set;

public class GroupOfEquivalence {

	private Set<String> identifiers;
	
	private String uniqueIdentifier;

	public GroupOfEquivalence(String uniqueIdentifier) {
		super();
		this.uniqueIdentifier = uniqueIdentifier;
		this.identifiers = new HashSet<String>();
	}

	public Set<String> getIdentifiers() {
		return identifiers;
	}

	public void setIdentifiers(Set<String> identifiers) {
		this.identifiers = identifiers;
	}

	public String getUniqueIdentifier() {
		return uniqueIdentifier;
	}

	public void setUniqueIdentifier(String uniqueIdentifier) {
		this.uniqueIdentifier = uniqueIdentifier;
	}
}
