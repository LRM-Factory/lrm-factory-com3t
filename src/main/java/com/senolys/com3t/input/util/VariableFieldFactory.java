package com.senolys.com3t.input.util;

import com.senolys.com3t.input.analysis.model.Datafield;
import com.senolys.com3t.input.analysis.model.Subfield;

public class VariableFieldFactory {
	
	public static Datafield createField(String tag, String code, String value) {
		
		Datafield datafield = new Datafield();
		datafield.setTag(tag);
		datafield.getSubfields().add(new Subfield(code,value));
		return datafield;
	}

}
