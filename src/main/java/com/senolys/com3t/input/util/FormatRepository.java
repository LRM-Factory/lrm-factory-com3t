package com.senolys.com3t.input.util;

import java.util.ArrayList;
import java.util.List;

public class FormatRepository {
	
	public static Format getFormatFromString(String s){
		if(s.equals(Format.UNIMARC.name())){
			return Format.UNIMARC;
		}else{
			return Format.MARC21;
		}
	}
	
	public static List<String> getAllFormats(){
		List<String> formats = new ArrayList<String>();
		formats.add(Format.UNIMARC.name());
		formats.add(Format.MARC21.name());
		return formats;
	}

}
