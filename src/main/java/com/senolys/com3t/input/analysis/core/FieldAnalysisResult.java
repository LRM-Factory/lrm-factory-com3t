package com.senolys.com3t.input.analysis.core;

import java.util.ArrayList;
import java.util.List;

import com.senolys.com3t.input.format.Metadata;
import com.senolys.com3t.input.view.View;

/**
 * Result of a specific algorithm of field analysis
 * @author Joffrey
 *
 */
public class FieldAnalysisResult {
	
	private Metadata metadata;
	
	private List<View> views;
	
	public FieldAnalysisResult(Metadata metadata) {
		super();
		this.metadata = metadata;
		this.views = new ArrayList<View>();
	}

	public Metadata getMetadata() {
		return metadata;
	}

	public void setMetadata(Metadata metadata) {
		this.metadata = metadata;
	}

	public List<View> getViews() {
		return views;
	}

	public void setViews(List<View> views) {
		this.views = views;
	}

}
