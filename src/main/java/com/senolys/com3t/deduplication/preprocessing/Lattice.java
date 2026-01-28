package com.senolys.com3t.deduplication.preprocessing;

import java.util.HashMap;
import java.util.LinkedList;
import java.util.Map;

public class Lattice {
	
	private Map<Integer, LinkedList<Map<Integer, String>>> data;

	public Lattice() {
		this.data = new HashMap<Integer, LinkedList<Map<Integer, String>>>();
	}

	public Map<Integer, LinkedList<Map<Integer, String>>> getData() {
		return data;
	}

	public void setData(Map<Integer, LinkedList<Map<Integer, String>>> data) {
		this.data = data;
	}
}
