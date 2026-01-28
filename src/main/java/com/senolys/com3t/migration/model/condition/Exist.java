package com.senolys.com3t.migration.model.condition;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

import com.senolys.com3t.input.analysis.function.Function;

public class Exist extends Function{
	
	public final static String name = "EXIST";

	public Exist() {
		super(name);
	}
	
	@Override
	public List<Object> evaluateData(Map<Object,LinkedList<String>> data){	
		List<Object> result = new ArrayList<Object>();
		Boolean ok = false;
		for (Iterator<LinkedList<String>> iterator = data.values().iterator(); iterator.hasNext();) {
			List<String> objects = iterator.next();
			if(objects != null && objects.size() > 0){
				result.add(Boolean.valueOf(true));
				ok = true;
				break;
			}
		}
		
		if(!ok){
			result.add(Boolean.valueOf(false));
		}
		
		return result;
	}

}
