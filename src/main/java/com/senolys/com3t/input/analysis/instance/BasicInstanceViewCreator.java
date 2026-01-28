package com.senolys.com3t.input.analysis.instance;

import java.util.ArrayList;
import java.util.List;

import com.senolys.com3t.input.analysis.core.FieldAggregateData;
import com.senolys.com3t.input.analysis.core.FieldAnalysisComponent;
import com.senolys.com3t.input.view.View;

@SuppressWarnings("serial")
public class BasicInstanceViewCreator extends FieldAnalysisComponent {

	private final static String SEMANTIC = "BASIC";

	public BasicInstanceViewCreator() {
		super(SEMANTIC, 0);
	}

	@Override
	public List<View> evaluate(FieldAggregateData field) {
		List<View> views = new ArrayList<View>();

		View v = new View(field.getMetadata());
		views.add(v);

		return views;
	}
}
