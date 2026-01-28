package com.senolys.com3t.input.util;

import com.senolys.com3t.input.analysis.model.Datafield;
import com.senolys.com3t.input.analysis.model.DocumentRecord;
import com.senolys.com3t.input.analysis.model.Subfield;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.LinkedList;

public class MARCUtils {

	public DocumentRecord cleanRecord(DocumentRecord r) {

		return createDeduplicationKeys(r);
	}

	public DocumentRecord createDeduplicationKeys(DocumentRecord r) {

		DocumentRecord.Builder builder = new DocumentRecord.Builder();
		builder.setId(r.getId());
		builder.setControlNumber(r.getControlNumber());
		builder.setProject(r.getProject());
		builder.setDatafields(new ArrayList<>(r.getDatafields()));

		String title = null;
		String type = null;
		String volume = null;
		String genre = null;
		String langue = null;
		LinkedList<String> authors = new LinkedList<String>();
		LinkedList<String> secAuthors = new LinkedList<String>();
		String finalWorkKey = null;
		String id = r.getControlNumber();

		for (Datafield df : r.getDatafields()) {

			if (df.getTag().equals("200")) {

				title = (df.getSubfield("a") != null) ? df.getSubfield("a").getData() : title;
				type = (df.getSubfield("b") != null) ? df.getSubfield("b").getData() : type;
			} else if (df.getTag().equals("700")) {
				if (df.getSubfield("3") != null) {
					authors.add(df.getSubfield("3").getData());
				}
			} else if (df.getTag().equals("702") && df.getSubfield("3") != null) {
				if (df.getSubfield("3") != null) {
					secAuthors.add(df.getSubfield("3").getData());
				}
			} else if (df.getTag().equals("608")) {
				genre = (df.getSubfield("9") != null) ? df.getSubfield("9").getData() : null;
			} else if (df.getTag().equals("101")) {
				langue = (df.getSubfield("a") != null) ? df.getSubfield("a").getData() : null;

			}
		}

		if (id != null && title != null) {

			// Prepare the Work key
			String temporaryKey = title;
			for (String aut : authors) {
				temporaryKey = temporaryKey.concat(aut);
			}

			for (String secAut : secAuthors) {
				temporaryKey = temporaryKey.concat(secAut);
			}
			temporaryKey = (type != null) ? temporaryKey.concat(type) : temporaryKey;
			temporaryKey = (volume != null) ? temporaryKey.concat(volume) : temporaryKey;
			finalWorkKey = (clean(temporaryKey)).toLowerCase();

			// Prepare the Expression key
			temporaryKey = (langue != null) ? temporaryKey.concat(langue) : temporaryKey;
			temporaryKey = (genre != null) ? temporaryKey.concat(genre) : temporaryKey;
			String finalExpressionKey = (clean(temporaryKey)).toLowerCase();

			// Add the specific key to the record
			builder.addField("200", new Subfield("7", finalWorkKey));
			builder.addField("200", new Subfield("8", finalExpressionKey));
		}
		
		return builder.build();
	}

	public String clean(String dirty) {

		if (dirty != null) {

			char[] charfield = dirty.toCharArray();

			String clean = "";

			for (int i = 0; i < charfield.length; i++) {

				if (Character.isLetter(charfield[i])) {

					String normalized = Normalizer.normalize(String.valueOf(Character.toLowerCase(charfield[i])),
							Normalizer.Form.NFD);
					normalized = normalized.replaceAll("[\\p{InCombiningDiacriticalMarks}]", "");
					clean += normalized;
				} else if (Character.isDigit(charfield[i])) {
					clean += charfield[i];
				}
			}
			if (clean.length() > 0) {
				return clean;
			} else {
				return dirty;
			}
		} else
			return null;

	}

	public String cleanDigit(String dirty) {

		if (dirty != null) {
			char[] charfield = dirty.toCharArray();
			String clean = "";
			for (int i = 0; i < charfield.length; i++) {
				if (Character.isDigit(charfield[i])) {
					clean += charfield[i];
				}
			}

			if (clean.length() > 0) {
				return clean;
			} else {
				return dirty;
			}
		} else
			return null;

	}

}
