package com.senolys.com3t.deduplication.preprocessing;

import java.util.HashMap;
import java.util.Map;

public class Statistic {
	
	private int max = 1;
	
	private int min = 1;
		
	private Double avs = 0.0;
	private Double harm = 0.0;
	
	private Map<Integer,Integer> subFrequencies = new HashMap<Integer,Integer>();
	
	public int getMax() {
		return max;
	}

	public void setMax(int max) {
		this.max = max;
	}

	public int getMin() {
		return min;
	}

	public void setMin(int min) {
		this.min = min;
	}

	public Double getAvs() {
		return avs;
	}

	public void setAvs(Double avs) {
		this.avs = avs;
	}

	public Double getHarm() {
		return harm;
	}

	public void setHarm(Double harm) {
		this.harm = harm;
	}

	public Map<Integer, Integer> getSubFrequencies() {
		return subFrequencies;
	}

	public void setSubFrequencies(Map<Integer, Integer> subFrequencies) {
		this.subFrequencies = subFrequencies;
	}
}
