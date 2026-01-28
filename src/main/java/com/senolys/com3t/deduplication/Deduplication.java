package com.senolys.com3t.deduplication;

import java.awt.RenderingHints.Key;
import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

import com.senolys.com3t.deduplication.decision.Matcher;
import com.senolys.com3t.deduplication.decision.StringSimilarityMatcher;
import com.senolys.com3t.deduplication.indexing.Indexer;
import com.senolys.com3t.deduplication.indexing.PairRange;
import com.senolys.com3t.deduplication.indexing.pairrange.Partition;
import com.senolys.com3t.deduplication.model.Dataset;
import com.senolys.com3t.deduplication.model.Pair;
import com.senolys.com3t.deduplication.preprocessing.BilbohPreProcessing;
import com.senolys.com3t.deduplication.preprocessing.Preprocessor;

/**
 * Abstract container to every elements necessary of the deduplication process.
 * 
 * PreProcessing aims at finding the best Blocking Keys
 * Blocking aims at reducing the space of comparisons by creating relevant factor groups/containers of pairs
 * Indexing aims at load-balance the process (= efficiently split blocking clusters entities into balanced parallel groups of comparisons)
 * Matching aims at using string similarity methods to compare entities and decide similarities
 *
 */
public class Deduplication {
	
	private Dataset dataset;
	
	private Preprocessor preProcesser;
	
	private Indexer indexer;
	
	private Matcher matcher;
	
	private LinkedList<Key> keys;

	public Deduplication(Dataset dataset) {
		super();
		this.dataset = dataset;
		preProcesser = new BilbohPreProcessing();

		indexer = new PairRange();
		indexer.setIndex(10);
		
		matcher = new StringSimilarityMatcher();
		this.keys = new LinkedList<Key>();
	}

	
	public List<Pair> process(Boolean equality) throws IOException{
		
		Integer bestCombination = preProcesser.process(dataset.getData(), dataset.getBlockingAttrs());
		
		List<Partition> ps = new ArrayList<Partition>();
		Partition p1 = new Partition(1);
		if(preProcesser.getDataset().size() > 0){
			
				if(preProcesser.getDataset().get(bestCombination) != null){
				
					p1.getEntities().addAll(preProcesser.getDataset().get(bestCombination));
			
				}else{
					p1.getEntities().addAll(dataset.getData());
				}
				
				ps.add(p1);
				
				indexer.setPartitions(ps);
				indexer.process();
								
				matcher.process(indexer.getPairs(), equality);
				
				return matcher.getPairs();
		}else{
			return null;
		}

	}

	public Preprocessor getPreProcesser() {
		return preProcesser;
	}

	public void setPreProcesser(Preprocessor preProcesser) {
		this.preProcesser = preProcesser;
	}

	public Indexer getIndexer() {
		return indexer;
	}

	public void setIndexer(Indexer indexer) {
		this.indexer = indexer;
	}

	public Matcher getMatcher() {
		return matcher;
	}

	public void setMatcher(Matcher matcher) {
		this.matcher = matcher;
	}

	public LinkedList<Key> getKeys() {
		return keys;
	}

	public void setKeys(LinkedList<Key> keys) {
		this.keys = keys;
	}


	public Dataset getDataset() {
		return dataset;
	}


	public void setDataset(Dataset dataset) {
		this.dataset = dataset;
	}
}
