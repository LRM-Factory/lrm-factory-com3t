package com.senolys.com3t.deduplication.indexing;

import java.util.ArrayList;
import java.util.List;

import com.senolys.com3t.deduplication.indexing.pairrange.Partition;
import com.senolys.com3t.deduplication.model.Pair;

public interface Indexer {
	
	void setPartitions(List<Partition> partitions);
	
	void process();
	
	static List<String> getAllIndexerNames() {
		List<String> result = new ArrayList<String>();
		result.add(PairRange.class.getSimpleName());
		return result;
    }
	
	List<Pair> getPairs();
	
	void setIndex(int index);

}
