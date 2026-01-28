package com.senolys.com3t.input.analysis.core;

public class StatisticsRepository {

	public static StatisticsVocabulary getFromName(String s){
		if(s.equals(StatisticsVocabulary.METADATA_STATISTICS.name())){
			return StatisticsVocabulary.METADATA_STATISTICS;
		}
		else if(s.equals(StatisticsVocabulary.PATTERN_STATISTICS.name())){
			return StatisticsVocabulary.PATTERN_STATISTICS;
		}
		else if(s.equals(StatisticsVocabulary.REQUIREMENT_STATISTICS.name())){
			return StatisticsVocabulary.REQUIREMENT_STATISTICS;
		}else{
			return null;
		}
	}
}
