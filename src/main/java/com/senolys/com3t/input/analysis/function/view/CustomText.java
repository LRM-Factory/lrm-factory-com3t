package com.senolys.com3t.input.analysis.function.view;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

import com.senolys.com3t.input.analysis.function.Function;

/**
 * Function of a View to add a custom text instead of the Metadata original value
 * @author Joffrey
 *
 */
public class CustomText extends Function{
	
	public final static String name = "CUSTOMTEXT";
	
	public List<Object> evaluateData(Map<Object, LinkedList<String>> data) {

		List<Object> result = new ArrayList<Object>();
		result.add(this.getData());
		return result;
	}
	
	@Override
	public void reset() {
		//this.setData("");
	}

	public CustomText() {
		super(name);
	}

	public CustomText(String data) {
		super(name, data);
	}
}
