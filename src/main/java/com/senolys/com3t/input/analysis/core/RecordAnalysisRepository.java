package com.senolys.com3t.input.analysis.core;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import com.senolys.com3t.input.analysis.metadata.AuthorityResponsability;
import com.senolys.com3t.input.analysis.metadata.LanguageOfTheResource;
import com.senolys.com3t.input.analysis.metadata.ProperTitle;
import com.senolys.com3t.input.analysis.metadata.PublicationDate;
import com.senolys.com3t.input.analysis.metadata.RecordID;
import com.senolys.com3t.input.analysis.metadata.RelatorCode;
import com.senolys.com3t.input.pattern.Adaptation;
import com.senolys.com3t.input.pattern.Augmentation;
import com.senolys.com3t.input.pattern.Translation;

/**
 * The repository of all algorithms needed for doing the record analysis.
 * @author Joffrey
 *
 */
@SuppressWarnings("serial")
public class RecordAnalysisRepository implements Serializable{
	
	private List<MetadataAnalysisComponent> componants;
	
	private List<RecordAnalysisResult> messages;

	public RecordAnalysisRepository() {
		super();
		this.componants = new ArrayList<MetadataAnalysisComponent>();
		this.messages = new ArrayList<RecordAnalysisResult>();
		this.initialization();
	}
	
	/**
	 * Method that add all the selected algorithms to be used for the analysis of a record
	 */
	public void initialization(){
		
		// Missings
		componants.add(new AuthorityResponsability());
		//componants.add(new OriginalTitle());
		componants.add(new ProperTitle());
		componants.add(new PublicationDate());
		componants.add(new RecordID());
		componants.add(new LanguageOfTheResource());
		componants.add(new RelatorCode());
		
		// Patterns
		componants.add(new Translation());
		componants.add(new Adaptation());
		componants.add(new Augmentation());
		
	}
	
	public int computeResults(){
		int score = 0;
		for (Iterator<MetadataAnalysisComponent> iterator = componants.iterator(); iterator.hasNext();) {
			MetadataAnalysisComponent componant = iterator
					.next();
			RecordAnalysisResult m = componant.getWarning();
			if(m != null){
				score += m.getLevel();
				messages.add(m);
			}
		}
		return score;
	}

	public List<MetadataAnalysisComponent> getComponants() {
		return componants;
	}

	public void setComponants(List<MetadataAnalysisComponent> componants) {
		this.componants = componants;
	}

	public List<RecordAnalysisResult> getMessages() {
		return messages;
	}

	public void setMessages(List<RecordAnalysisResult> messages) {
		this.messages = messages;
	}
	
}
