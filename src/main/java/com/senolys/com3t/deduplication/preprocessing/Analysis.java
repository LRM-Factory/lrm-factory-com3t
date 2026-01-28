package com.senolys.com3t.deduplication.preprocessing;

import java.util.Map;
import java.util.Map.Entry;

public class Analysis {
	
	@SuppressWarnings("removal")
	public Statistic process(Map<String,Integer> pairs){
		Double sum = new Double(0);
		Double sumHarm = new Double(0);
		Statistic st = new Statistic();
		int max = 1;
		int min = 1;
		for (Entry<String, Integer> entry : pairs.entrySet()) {
			Integer val = entry.getValue();
			if(val > 0){
				max = val > max ? val : max;
				min = val < min ? val : min;
				Double value = new Double(val);
				sum += value;
				sumHarm += (1.0) / value;
				Integer subFreq = st.getSubFrequencies().get(val);
				if(subFreq == null){
					subFreq = 0;
				}
				st.getSubFrequencies().put(val, subFreq+1);
			}
		}
		
		st.setMin(min);
		st.setMax(max);
		if(pairs.size() > 0){
			st.setAvs(sum / new Double(pairs.size()));
		}
		if(sumHarm > 0){
			st.setHarm(pairs.size()/sumHarm);
		}
		return st;
	}

}
