package com.senolys.com3t.input.analysis.metadata;

import com.senolys.com3t.input.analysis.core.RecordAnalysisResult;
import com.senolys.com3t.input.format.Metadata;

@SuppressWarnings("serial")
/**
 * This case is specific, thus the evaluation method (from requirement) are
 * overridden. The presence of an original language without an original
 * title must be raised as a warning unless the original language is the
 * same as the current language (i.e., the language of the record).
 */
public class OriginalTitle extends Requirement {

	private String currentLanguage;

	private String originalLanguage;

	private Boolean originalTitle = false;

	private final static String SEMANTIC = "ORIGINAL_TITLE";

	public OriginalTitle() {
		super(SEMANTIC,2);

	}

	@Override
	public void evaluate(Metadata m, String data) {
		if (m.getValue().equals("LANGUAGE_OF_THE_RESSOURCE")) {
			currentLanguage = data;
		} else if (m.getValue().equals("LANGUAGE_OF_THE_ORIGINAL_WORK")) {
			originalLanguage = data;
		} else if (m.getValue().equals("AUTHORITY_NAME_OF_THE_ORIGINAL_TRANSLATION")) {
			originalTitle = true;
		}
	}

	@Override
	public RecordAnalysisResult getWarning() {
		if(originalTitle){
			return null;
		}else{
			if(originalLanguage == null){
				return null;
			}else{
				if(originalLanguage.equals(currentLanguage)){
					return null;
				}
				else if(currentLanguage != null){
					this.setNotSatisfied(true);
					return new RecordAnalysisResult("MISSING","ORIGINAL_TITLE",this.getLevel());
				}else{
					this.setNotSatisfied(true);
					return new RecordAnalysisResult("MISSING","ORIGINAL_TITLE and CURRENT LANGUAGE_OF_THE_RESSOURCE",this.getLevel());
				}
			}
		}
	}

	public String getCurrentLanguage() {
		return currentLanguage;
	}

	public void setCurrentLanguage(String currentLanguage) {
		this.currentLanguage = currentLanguage;
	}

	public String getOriginalLanguage() {
		return originalLanguage;
	}

	public void setOriginalLanguage(String originalLanguage) {
		this.originalLanguage = originalLanguage;
	}

}
