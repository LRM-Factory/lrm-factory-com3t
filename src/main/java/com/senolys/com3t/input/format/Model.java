package com.senolys.com3t.input.format;

public interface Model {
	
	Metadata getMetadata(String input);
	
	String getCode(String datafield, String subfield);

}
