package com.senolys.com3t.input.analysis.function.view;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import com.senolys.com3t.input.analysis.function.Function;
import com.senolys.com3t.input.format.Metadata;
import com.senolys.com3t.input.pattern.Translation;

public class Translator extends Function{

	public final static String name = "TRANSLATOR";
	
	public Translator() {
		super(name);
	}

	public Translator(String data) {
		super(name,data);
	}

	public List<Object> evaluateData(Map<Object,LinkedList<String>> data){
		
		Translation translation = new Translation();
		List<Object> result = new ArrayList<Object>();
		
		for (Entry<Object, LinkedList<String>> entry : data
				.entrySet()) {
			String key = (String)entry.getKey();
			LinkedList<String> value = entry.getValue();
			
			if(this.getOkRelatorCode()){
				result.addAll(value);
			}else{
				Metadata m = new Metadata("",key,null,false);
				for (Iterator<String> iterator = value.iterator(); iterator.hasNext();) {
					String d = iterator.next();
					translation.evaluateRelatorCode(m, d);
				}
				if(translation.getRelatorCode()){
					this.setOkRelatorCode(true);
					result.addAll(value);
				}
			}
		}

		return result;
	}
	
	@Override
	public void reset(){
		this.setOkRelatorCode(false);
	}
}
