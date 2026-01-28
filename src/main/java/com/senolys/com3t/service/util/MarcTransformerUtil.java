package com.senolys.com3t.service.util;

public class MarcTransformerUtil {

	// For 6XX Fields
	private Boolean identifierFound = false;
	private Boolean labelFound = false;

	public MarcTransformerUtil() {
		super();
		this.identifierFound = false;
		this.labelFound = false;
	}

	public MarcTransformerUtil(Boolean identifierFound, Boolean labelFound) {
		super();
		this.identifierFound = identifierFound;
		this.labelFound = labelFound;
	}

	/**
	 * Specific modification in the record's field when loading data into elastic
	 * 
	 * @param tag
	 * @param code
	 * @param data
	 * @return
	 */
	public MarcFieldTriple updateField(String tag, String code, String data) {

		// ### 210 / 214 Tag (210 should be considered as 214)
		/*if (tag.equals("210")) {
			return new MarcFieldTriple("214", code, data);
		}*/

		// ### 7XX Fields (700, 701 and 702 are the same group)
		if (tag.startsWith("72")) {
			return new MarcFieldTriple("720", code, data);
		} else if (tag.startsWith("71")) {
			return new MarcFieldTriple("710", code, data);
		} else if (tag.startsWith("7")) {
			return new MarcFieldTriple("700", code, data);
		}

		// ### 6XX Fields (keep only one $3 and one $a per group)
		else if (tag.startsWith("6")) {
			if (identifierFound && (code.equals("3") || code.equals("9"))) {
				// If another identifier has been added to the field area, we push the subfield
				// into another code
				return new MarcFieldTriple(tag, "6", data);
			} else if (labelFound && code.equals("a")) {
				// If another label $a has been added to the field area, we push the subfield
				// into another code
				return new MarcFieldTriple(tag, "8", data);
			} else if (code.equals("3") || code.equals("9")) {
				identifierFound = true;
				return new MarcFieldTriple(tag, code, data);
			} else if (code.equals("a")) {
				labelFound = true;
				return new MarcFieldTriple(tag, code, data);
			}
		}

		return new MarcFieldTriple(tag, code, data);
	}

	public Boolean getIdentifierFound() {
		return identifierFound;
	}

	public void setIdentifierFound(Boolean identifierFound) {
		this.identifierFound = identifierFound;
	}

	public Boolean getLabelFound() {
		return labelFound;
	}

	public void setLabelFound(Boolean labelFound) {
		this.labelFound = labelFound;
	}

}
