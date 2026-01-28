package com.senolys.com3t.deduplication.preprocessing;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

import com.senolys.com3t.deduplication.model.Entity;

public interface Preprocessor {
	
	Integer process(List<Entity> entities, LinkedList<String> keys);
	
	Map<Integer, List<Entity>> getDataset();
	
	static List<String> getAllPreProcesserNames() {
		List<String> result = new ArrayList<String>();
		result.add(BilbohPreProcessing.class.getSimpleName());
		return result;
    }
}
