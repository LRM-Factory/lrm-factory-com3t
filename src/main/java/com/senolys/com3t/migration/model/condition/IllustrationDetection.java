package com.senolys.com3t.migration.model.condition;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import com.senolys.com3t.input.analysis.function.Function;
import com.senolys.com3t.input.format.Metadata;
import com.senolys.com3t.input.pattern.Augmentation;

public class IllustrationDetection extends Function{

	public final static String name = "ILLUSTRATION";

	public IllustrationDetection() {
		super(name);
	}
	
	@Override
	public List<Object> evaluateData(Map<Object,LinkedList<String>> data){	
		List<Object> result = new ArrayList<Object>();
		
		Augmentation illustration = new Augmentation();
		
		for (Entry<Object, LinkedList<String>> entry : data
				.entrySet()) {
			Object key = entry.getKey();
			LinkedList<String> value = entry.getValue();
			Metadata m = new Metadata("",(String)key,null,false);
			for (Iterator<String> iterator = value.iterator(); iterator.hasNext();) {
				String val = iterator.next();
				illustration.evaluate(m, val);
			}
		}
		
		if(illustration.getWarning() != null && illustration.getWarning().getMessage() != null 
				&& (illustration.getWarning().getMessage().equals("RelatorCodeIllustrator"))){
			result.add(Boolean.valueOf(true));
		}

		return result;
	}
}
