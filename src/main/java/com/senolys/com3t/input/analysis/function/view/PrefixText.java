package com.senolys.com3t.input.analysis.function.view;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import com.senolys.com3t.input.analysis.function.Function;

/**
 * Function of a View to add a custom text instead of the Metadata original value
 * @author Joffrey
 *
 */
public class PrefixText extends Function{
	
	public final static String name = "PREFIXTEXT";
	
	public List<Object> evaluateData(Map<Object, LinkedList<String>> data) {
		List<Object> result = new ArrayList<Object>();
		
		for (Entry<Object, LinkedList<String>> entry : data
				.entrySet()) {
			LinkedList<String> value = entry.getValue();
			
			for (Iterator<String> iterator = value.iterator(); iterator.hasNext();) {
				String d = iterator.next();
				result.add(this.getData()+d);
			}
		}
		return result;
	}
	
	@Override
	public void reset() {
		//this.setData("");
	}

	public PrefixText() {
		super(name);
	}

	public PrefixText(String data) {
		super(name, data);
	}
}
