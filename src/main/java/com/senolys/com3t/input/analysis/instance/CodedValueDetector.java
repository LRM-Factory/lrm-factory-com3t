package com.senolys.com3t.input.analysis.instance;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import com.senolys.com3t.input.analysis.core.FieldAggregateData;
import com.senolys.com3t.input.analysis.core.FieldAnalysisComponent;
import com.senolys.com3t.input.analysis.model.Data;
import com.senolys.com3t.input.view.View;


@SuppressWarnings("serial")
public class CodedValueDetector extends FieldAnalysisComponent {

	private final static String SEMANTIC = "CODED_VALUE";

	public CodedValueDetector() {
		super(SEMANTIC, 0);
	}

	@SuppressWarnings({ "rawtypes" })
	@Override
	public List<View> evaluate(FieldAggregateData field) {
		
		List<View> views = new ArrayList<View>();
		for (Iterator iterator = field.getDatas().iterator(); iterator.hasNext();) {
			Data d = (Data) iterator.next();
			field.getReport().getCodes().add(d.getValue());
		}
		
		// for now, we do not create a view in this analyzer. We just add coded data in the field.
		return views;
	}
}
