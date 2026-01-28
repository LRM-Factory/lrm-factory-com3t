package com.senolys.com3t.input.util;

public class TypeRepository {

	public static Type getTypeFromString(String s){
		if(s.equals(Type.MARCXML.name())){
			return Type.MARCXML;
		}else{
			return null;
		}
	}
}
