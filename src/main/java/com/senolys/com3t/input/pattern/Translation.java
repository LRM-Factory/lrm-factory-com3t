package com.senolys.com3t.input.pattern;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import com.senolys.com3t.input.analysis.core.RecordAnalysisResult;
import com.senolys.com3t.input.format.Metadata;
import com.senolys.com3t.input.format.MetadataVocabulary;

@SuppressWarnings("serial")
public class Translation extends BiblioPattern {

	private String properTitle;
	private String parallelTitle;

	private String resourceLanguage;
	private String originalLanguage;

	private Boolean linkedEntry = false;
	private Boolean variantTitle = false;
	private Boolean differentLanguage = false;
	private Boolean relatorCode = false;
	private Boolean isbd = false;

	public Translation() {
		super("TRANSLATION", 1);
	}

	@Override
	public void evaluate(Metadata v, String data) {

		evaluateLinkedEntry(v);
		evaluateRelatorCode(v, data);
		evaluateLanguages(v, data);
		evaluateVariantTitle(v, data);
		evaluateISBD(v, data);
	}
	
	/**
	 * Generate the useful strings for displaying the pattern's information
	 */
	@Override
	public RecordAnalysisResult getWarning() {
		
		String message = null;
		if(linkedEntry){
			message = "LinkedEntry";
			setDescription("Presence of the Linked Entry field for Translation");
		}
		else if(relatorCode){
			message = "RelatorCodeTranslator";
			setDescription("Presence of a contributor with relator code Translator");
		}
		else if(differentLanguage){
			message = "DifferentLanguages";
			setDescription("The language of the resource is different than the original language");
		}
		else if(variantTitle){
			message = "VariantTitles";
			setDescription("Presence of a different title in the variant title's field");
		}
		else if(isbd){
			message = "ISBDParallelTitles";
			setDescription("Detection of ISBD translation pattern using the equal sign for two titles");
		}
		
		if(message != null){
			return new RecordAnalysisResult("Translation",message,this.getLevel());
		}else{
			return null;
		}
	}

	public void evaluateLinkedEntry(Metadata v) {
		if (!linkedEntry
				&& v.getValue().equals(
						MetadataVocabulary.TRANSLATION_ORIGINAL_TITLE.name())) {
			linkedEntry = true;
		}
	}

	public void evaluateVariantTitle(Metadata v, String data) {
		if (!variantTitle) {
			if (v.getValue().equals(MetadataVocabulary.PARALLEL_TITLE.name())) {
				parallelTitle = data;
			} else if (v.getValue().equals(
					MetadataVocabulary.TITLE_PROPER.name())) {
				properTitle = data;
			}

			if (parallelTitle != null && properTitle != null
					&& !parallelTitle.equals(properTitle)) {
				variantTitle = true;
			}
			
		}
	}

	public void evaluateLanguages(Metadata v, String data) {

		if (!differentLanguage) {
			if (v.getValue().equals(
					MetadataVocabulary.LANGUAGE_OF_THE_RESOURCE.name())) {
				resourceLanguage = data;
			} else if (v.getValue().equals(
					MetadataVocabulary.LANGUAGE_OF_THE_ORIGINAL_WORK.name())) {
				originalLanguage = data;
			}

			if (resourceLanguage != null && originalLanguage != null
					&& !resourceLanguage.equals(originalLanguage)) {
				differentLanguage = true;
			}
		}
	}

	public void evaluateRelatorCode(Metadata v, String data) {

		if (!relatorCode
				&& (v.getValue().equals(MetadataVocabulary.SECONDARY_RESP_RELATOR_CODE.name()) || 
						v.getValue().equals(MetadataVocabulary.PRIMARY_RESP_RELATOR_CODE.name()) || 
						v.getValue().equals(MetadataVocabulary.ALTERNATIVE_RESP_RELATOR_CODE.name()) )) {
			if(data.equals("t") || data.equals("trl") || data.equals("730")){
				relatorCode = true;
			}
		}
	}
	
	public void evaluateISBD(Metadata v, String data) {

		if (!isbd && v.getValue().equals(
				MetadataVocabulary.TITLE_PROPER.name())) {
			String regex = ".* = .*";
			Pattern pattern = Pattern.compile(regex);
			Matcher matcher = pattern.matcher(data);
			while(matcher.find()) {
				isbd = true;
			}	
		}
	}

	public Boolean getLinkedEntry() {
		return linkedEntry;
	}

	public void setLinkedEntry(Boolean linkedEntry) {
		this.linkedEntry = linkedEntry;
	}

	public Boolean getVariantTitle() {
		return variantTitle;
	}

	public void setVariantTitle(Boolean variantTitle) {
		this.variantTitle = variantTitle;
	}

	public Boolean getDifferentLanguage() {
		return differentLanguage;
	}

	public void setDifferentLanguage(Boolean differentLanguage) {
		this.differentLanguage = differentLanguage;
	}

	public Boolean getRelatorCode() {
		return relatorCode;
	}

	public void setRelatorCode(Boolean relatorCode) {
		this.relatorCode = relatorCode;
	}

	public Boolean getIsbd() {
		return isbd;
	}

	public void setIsbd(Boolean isbd) {
		this.isbd = isbd;
	}

	public String getOriginalLanguage() {
		return originalLanguage;
	}

	public void setOriginalLanguage(String originalLanguage) {
		this.originalLanguage = originalLanguage;
	}

}
