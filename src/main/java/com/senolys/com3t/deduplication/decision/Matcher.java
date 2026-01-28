package com.senolys.com3t.deduplication.decision;

import java.util.ArrayList;
import java.util.List;

import com.senolys.com3t.deduplication.model.Pair;

public interface Matcher {
	
	static List<String> getAllMatcherNames() {
		List<String> result = new ArrayList<String>();
		result.add(StringSimilarityMatcher.class.getSimpleName());
		return result;
    }
	
	void process(List<Pair> toProcess, Boolean equality);
	
	List<Pair> getPairs();

}
