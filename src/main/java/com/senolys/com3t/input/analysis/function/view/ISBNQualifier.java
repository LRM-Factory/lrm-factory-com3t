package com.senolys.com3t.input.analysis.function.view;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import com.senolys.com3t.input.analysis.function.Function;
import com.senolys.com3t.input.format.MetadataVocabulary;

public class ISBNQualifier extends Function {

	public final static String name = "ISBNQUALIFIER";
	
	private final List<String> values = new ArrayList<String>();

	public ISBNQualifier() {
		super(name);
		initialization();
	}

	public ISBNQualifier(String data) {
		super(name, data);
		initialization();
	}
	
	public void initialization(){
		values.add("PDF");
		values.add("Kindle");
	}

	@Override
	public List<Object> evaluateData(Map<Object,LinkedList<String>> data){
		
		List<Object> result = new ArrayList<Object>();
		if(this.getData() != null){
			for (Entry<Object, LinkedList<String>> entry : data
					.entrySet()) {
				String key = (String)entry.getKey();
				LinkedList<String> value = entry.getValue();
				if(key.equals(MetadataVocabulary.ISBN_QUALIFIER.name())){
					Boolean test = false;
					for (Iterator<String> iterator = value.iterator(); iterator.hasNext();) {
						// basic version
						String toTest = iterator.next();
						if(values.contains(toTest)){
							test = true;
							break;
						}
					}
					if(test){
						result.addAll(value);
					}
				}
			}
		}
		return result;
	}
	
	@Override
	public void reset(){
		
	}
}
