package com.senolys.com3t.input.view;

import java.util.Iterator;
import java.util.LinkedList;
import java.util.Objects;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.senolys.com3t.input.analysis.function.Function;
import com.senolys.com3t.input.format.Metadata;

@JsonInclude(JsonInclude.Include.NON_DEFAULT)
@JsonPropertyOrder({"identifier", "metadata", "functions"})
public class View {

	private Metadata metadata;

	private String identifier;

	private LinkedList<Function> functions = new LinkedList<>();

	public View(Metadata metadata) {
		super();
		this.metadata = metadata;
		this.functions = new LinkedList<Function>();
		computeIdentifier();
	}

	public View() {
		super();
	}

	public View(Metadata metadata, String identifier, LinkedList<Function> functions) {
		super();
		this.metadata = metadata;
		this.identifier = identifier;
		this.functions = functions;
	}

	public void computeIdentifier() {
		String id = "";
		for (Iterator<Function> iterator = functions.iterator(); iterator.hasNext();) {
			Function f = iterator.next();
			id += "::" + f.getIdentifier();
		}
		this.identifier = metadata.getValue() + id;
	}

	@Override
	public String toString() {
		return metadata.getValue() + " " + functions;
	}

	public String getIdentifier() {
		return identifier;
	}

	public void setIdentifier(String identifier) {
		this.identifier = identifier;
	}

	public LinkedList<Function> getFunctions() {
		return functions;
	}

	public void addFunction(Function filter) {
		this.functions.add(filter);
		computeIdentifier();
	}

	public void setFunctions(LinkedList<Function> filters) {
		this.functions = filters;
		computeIdentifier();
	}

	public Metadata getMetadata() {
		return metadata;
	}

	public void setMetadata(Metadata metadata) {
		this.metadata = metadata;
	}

	@Override
	public boolean equals(Object o) {
		if (this == o) return true;
		if (o == null || getClass() != o.getClass()) return false;
		View view = (View) o;
		return Objects.equals(metadata, view.metadata) && Objects.equals(identifier, view.identifier);
	}

	@Override
	public int hashCode() {
		return Objects.hash(metadata, identifier);
	}
}
