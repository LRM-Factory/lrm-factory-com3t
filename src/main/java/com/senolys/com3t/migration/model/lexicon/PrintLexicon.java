package com.senolys.com3t.migration.model.lexicon;

public class PrintLexicon {
	
	public static Boolean isPrint(String s){
		switch(s){
		case "OUV":
		case "ARE":
			return true;
		}
		return false;
	}
	
	public static Boolean isJournal(String s){
		switch(s){
		case "REV":
		case "PRE":
			return true;
		}
		return false;
	}
	
	public static Boolean isArticle(String s){
		switch(s){
		case "ARE":
		case "APR":
		case "FDR":
			return true;
		}
		return false;
	}
	
	public static Boolean isMultimedia(String s){
		switch(s){
		case "MUL":
			return true;
		}
		return false;
	}
	
	public static Boolean isBase(String s){
		switch(s){
		case "OUV":
		case "DICO":
		case "MAB":
		case "MEM":	
		case "MUL":		
		case "NOR":	
		case "OUVLV":
		case "POST":
		case "RAP":
		case "THE":
		case "AFF":	
			return true;
		}
		return false;
	}
	
	public static Boolean isBulletin(String s){
		switch(s){
		case "BUL":
			return true;
		}
		return false;
	}
	
	public static Boolean isLegis(String s){
		switch(s){
		case "TLEX":
			return true;
		}
		return false;
	}
	
	public static Boolean isChapter(String s){
		switch(s){
		case "CHAP":
			return true;
		}
		return false;
	}
	
	public static Boolean isRecommendation(String s){
		switch(s){
		case "RECO":
			return true;
		}
		return false;
	}

}
