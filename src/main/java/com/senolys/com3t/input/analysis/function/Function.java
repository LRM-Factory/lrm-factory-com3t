package com.senolys.com3t.input.analysis.function;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

import java.util.LinkedList;
import java.util.List;
import java.util.Map;

/**
 * A function represents the logic to extract a specific view of a field.
 * 
 * @author Joffrey
 *
 */
@JsonInclude(JsonInclude.Include.NON_DEFAULT)
@JsonPropertyOrder({"identifier", "name", "data", "okRelatorCode"})
public class Function {

	private String identifier;

	private String name;

	private String data = "";
	
	private Boolean okRelatorCode = false;

	public Function(final String name) {
		super();
		this.name = name;
		computeIdentifier();
	}

	public Function(final String name, final String data) {
		super();
		this.name = name;
		this.data = data;
		computeIdentifier();
	}

	public Function() {
		super();
	}

	public Function(String identifier, String name, String data) {
		super();
		this.identifier = identifier;
		this.name = name;
		this.data = data;
	}

	public void computeIdentifier() {

		if (name != null && data != null) {
			this.setIdentifier(clean(this.name + this.data));
		} else if (name != null) {
			this.setIdentifier(this.name + this.data);
		}

	}

	@Override
	public String toString() {
		return identifier;
	}

	/**
	 * Apply the algorithm of the function on data
	 * 
	 * @param data
	 * @return
	 */
	public List<Object> evaluateData(final Map<Object, LinkedList<String>> data) {

		// to be overrided
		return null;
	}

	public void reset() {

		// to be overrided
	}

	/**
	 * Remove all non-letter and non-digit characters
	 * @param dirty
	 * @return
	 */
	public String clean(final String dirty) {
		if (dirty != null) {
			final char[] charfield = dirty.toCharArray();
			String clean = "";
			for (final char element : charfield) {
				if (Character.isLetter(element)) {
					clean += element;
				} else if (Character.isDigit(element)) {
					clean += element;
				}
			}
			return clean;
		} else {
			return null;
		}
	}

	public String getName() {
		return name;
	}

	public void setName(final String name) {
		this.name = name;
		computeIdentifier();
	}

	public String getData() {
		return data;
	}

	public void setData(final String data) {
		this.data = data;
		computeIdentifier();
	}

	public String getIdentifier() {
		return identifier;
	}

	public void setIdentifier(final String identifier) {
		this.identifier = identifier;
	}

	public Boolean getOkRelatorCode() {
		return okRelatorCode;
	}

	public void setOkRelatorCode(Boolean okRelatorCode) {
		this.okRelatorCode = okRelatorCode;
	}
}
