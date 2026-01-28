package com.senolys.com3t.migration.model.condition;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import com.senolys.com3t.input.analysis.function.Function;
import com.senolys.com3t.input.format.Metadata;
import com.senolys.com3t.input.pattern.Translation;

public class TranslationDetection extends Function{

	public final static String name = "TRANSLATION";

	public TranslationDetection() {
		super(name);
	}
	
	@Override
	public List<Object> evaluateData(Map<Object,LinkedList<String>> data){	
		List<Object> result = new ArrayList<Object>();
		
		//System.out.println("Evaluate Translation with data: "+data);
		
		Translation trans = new Translation();
		
		for (Entry<Object, LinkedList<String>> entry : data
				.entrySet()) {
			Object key = entry.getKey();
			LinkedList<String> value = entry.getValue();
			Metadata m = new Metadata("",(String)key,null,false);
			for (Iterator<String> iterator = value.iterator(); iterator.hasNext();) {
				String val = iterator.next();
				trans.evaluate(m, val);
			}
		}
		
		if(trans.getWarning() != null && trans.getWarning().getMessage() != null 
				&& (trans.getWarning().getMessage().equals("LinkedEntry")
				|| trans.getWarning().getMessage().equals("DifferentLanguages")
				|| trans.getWarning().getMessage().equals("RelatorCodeTranslator"))
				){
			result.add(Boolean.valueOf(true));
		}
		

		return result;
	}
}
