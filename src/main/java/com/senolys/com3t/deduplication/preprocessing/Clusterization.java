package com.senolys.com3t.deduplication.preprocessing;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.logging.Logger;

import com.senolys.com3t.deduplication.model.Entity;

public class Clusterization {
	
	private static final Logger logger = Logger.getLogger(Clusterization.class.getName());

	private Map<String, List<Entity>> blocks;
	
	private Map<String,Integer> pairs;
	
	private List<Entity> onlyOne;

	public Clusterization() {
		blocks = new HashMap<String, List<Entity>>();
		pairs = new HashMap<String,Integer>();
	}

	public void process(List<Entity> dataset, int index) {
		
		logger.info("Starting (equality) clusterization of "+dataset.size()+" entities at index "+index);
		
		// Generate blocks
		for (Iterator<Entity> iterator = dataset.iterator(); iterator.hasNext();) {
			Entity e = iterator.next();
			String bk = e.getCandidateKey(index);
			if (!blocks.containsKey(bk)) {
				blocks.put(bk, new ArrayList<Entity>());
			}
			blocks.get(bk).add(e);
		}
		
		// Consolidate Blocks of 1 entity (into one big block)
		blocks.put("##onlyOne", new ArrayList<Entity>());
		List<String> keysToRemove = new ArrayList<String>();
		for (Entry<String, List<Entity>> entry : blocks
				.entrySet()) {
			// For each blocking key
			String key = entry.getKey();
			List<Entity> entities = entry.getValue();
			if(entities.size() == 1){
				blocks.get("##onlyOne").add(entities.get(0));
				keysToRemove.add(key);
			}
		}
		
		// Remove Blocks of 1 entity
		for (Iterator<String> iterator = keysToRemove.iterator(); iterator.hasNext();) {
			String s = iterator.next();
			blocks.remove(s);
		}
		logger.info(blocks.size()+" blocks (of entities) generated");
		
		// Computing number of pairs
		for (Entry<String, List<Entity>> entry : blocks
				.entrySet()) {
			String key = entry.getKey();
			List<Entity> entities = entry.getValue();
			Integer nbPairs = computeNbPairs(entities.size()).hashCode();
			pairs.put(key, nbPairs);
		}
		logger.info("Computation of candidate pairs...");
	}
	
	/**
	 * Number of unique pairs generated from the number of elements given
	 * n!/(n-r)!r!
	 * @param size
	 * @return
	 */
	public BigInteger computeNbPairs(int size){
		BigInteger denom = factorial(size-2).multiply(factorial(2));
		return factorial(size).divide(denom);
	}
	
	public static BigInteger factorial(int n) {
	    BigInteger produit = BigInteger.ONE;
	    BigInteger mul = BigInteger.ONE;
	    for (int i = 1; i <= n; i++ , mul = mul.add(BigInteger.ONE))
	        produit = produit.multiply(mul);
	    return produit;
	}

	public Map<String, List<Entity>> getBlocks() {
		return blocks;
	}

	public void setBlocks(Map<String, List<Entity>> blocks) {
		this.blocks = blocks;
	}

	public List<Entity> getOnlyOne() {
		return onlyOne;
	}

	public void setOnlyOne(List<Entity> onlyOne) {
		this.onlyOne = onlyOne;
	}

	public Map<String, Integer> getPairs() {
		return pairs;
	}

	public void setPairs(Map<String, Integer> pairs) {
		this.pairs = pairs;
	}
}
