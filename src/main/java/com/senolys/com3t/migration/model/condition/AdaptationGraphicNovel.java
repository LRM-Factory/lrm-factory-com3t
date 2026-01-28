package com.senolys.com3t.migration.model.condition;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

import com.senolys.com3t.input.analysis.function.Function;

public class AdaptationGraphicNovel extends Function{

	public final static String name = "ADAPTATIONGRAPHICNOVEL";
	
	private final List<String> values;

	public AdaptationGraphicNovel() {
		super(name);
		
		// initialization
		values = new ArrayList<String>();
		values.add("Manga");
	}
	
	@Override
	public List<Object> evaluateData(Map<Object,LinkedList<String>> data){	
		List<Object> result = new ArrayList<Object>();
		
		Boolean ok = false;
		for (Iterator<LinkedList<String>> iterator = data.values().iterator(); iterator.hasNext();) {
			List<String> objects = iterator.next();
			for (Iterator<String> iterator1 = objects.iterator(); iterator1.hasNext();) {
				String s = iterator1.next();
				if(values.contains(s)){
					result.add(Boolean.valueOf(true));
					ok = true;
					break;
				}
			}
			
			if(ok){
				break;
			}
		}
		return result;
	}
}
