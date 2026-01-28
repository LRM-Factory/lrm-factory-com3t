package com.senolys.com3t.input.analysis.function.view;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import org.apache.commons.lang3.StringUtils;

import com.senolys.com3t.input.analysis.function.Function;

/**
 * @author Joffrey
 *
 */
public class KeepMainTerm extends Function{
	
	public final static String name = "KEEPMAINTERM";
	
	public List<Object> evaluateData(Map<Object, LinkedList<String>> data) {
		List<Object> result = new ArrayList<Object>();
		
		for (Entry<Object, LinkedList<String>> entry : data
				.entrySet()) {
			LinkedList<String> value = entry.getValue();

			for (String d : value) {
				String[] tab = StringUtils.splitPreserveAllTokens(d);
				String max = "";
				for (String s : tab) {
					if (s.length() > max.length()) {
						max = s;
					}
				}
				result.add(max);
			}
		}
		if(result.isEmpty()){
			result.add("");
		}
		return result;
	}
	
	@Override
	public void reset() {
		//this.setData("");
	}

	public KeepMainTerm() {
		super(name);
	}

	public KeepMainTerm(String data) {
		super(name, data);
	}
}
