package com.senolys.com3t.deduplication.indexing.pairrange;

import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;

import com.senolys.com3t.deduplication.indexing.bdm.BlockDistributionMatrix;
import com.senolys.com3t.deduplication.model.Entity;

/**
 * This class is dedicated to the 2nd Map Action of the process. See each method
 * for more details.
 * 
 * @author Joffrey
 *
 */
public class Map2Action {

	/**
	 * Contains the initial entity indexes per BDM blocks
	 */
	private Enumeration en;

	/**
	 * The Block Distribution Matrix (see the paper)
	 */
	private BlockDistributionMatrix bdm;

	/**
	 * Contains the number of pairs to be processed in one single reducer
	 */
	private double comptsPerReduceTask;

	/**
	 * Will contains the result of the Map process. A combinaison between full
	 * <R,B,E> key and an Entity.
	 */
	private Map<PairRangeKey, EntityKeyPair> result;

	/**
	 * Contains a list of unique ranges identified by an Integer and associated
	 * with a unique entity. Indeed, the map action is called on each entities
	 * (and none on blocks).
	 */
	//private Map<Integer, PairBlocEntityIndexes> ranges;

	/**
	 * The constructor of the 2nd Map class. Here, the size of a reducer (in
	 * terms of number of pairs to be processed) is computed.
	 * 
	 * @param en
	 * @param bdm
	 * @param nbReduceTask
	 */
	@SuppressWarnings("removal")
	public Map2Action(Enumeration en, BlockDistributionMatrix bdm,
			Integer nbReduceTask) {
		super();
		this.en = en;
		this.bdm = bdm;
		this.comptsPerReduceTask = new Double(bdm.nbPairs())
				/ new Double(nbReduceTask);
		result = new HashMap<PairRangeKey, EntityKeyPair>();
		//ranges = new HashMap<Integer, PairBlocEntityIndexes>();
	}

	/**
	 * According to the paper, each 2nd Map process a single entity. For each
	 * one, the ranges Max and Min are computed to find the relevant ranges.
	 * This calculation is done from the BDM, the entity index and the block
	 * index of the entity processed. Here, its the RangeTool object which
	 * contains the calculation.
	 * 
	 * @param e
	 */
	public void MapAction(Entity e) {
		Map<Integer, PairBlocEntityIndexes> ranges = new HashMap<Integer, PairBlocEntityIndexes>();
		Integer bi = bdm
				.blockIndex(e.getBlockingKey());
		Integer ei = null;
		if (bi != null) {
			ei = en.getEntityIndex().get(bi);
			if (ei != null) {
				PairBlocEntityIndexes pbe = new PairBlocEntityIndexes(bi, ei);
				Integer nFreq = bdm.size(bi);
				Integer rangeMin = RangeTool.compute(0, Math.max(ei, 1), nFreq,
						bi, comptsPerReduceTask, bdm);
				Integer rangeMax = RangeTool.compute(Math.min(ei, nFreq - 2),
						nFreq - 1, nFreq, bi, comptsPerReduceTask, bdm);
				rangeMax = rangeMax < 0 ? 0 : rangeMax;
				ranges.put(rangeMin, pbe);
				ranges.put(rangeMax, pbe);

				/*
				 * logger.debug("RangeMin : "+rangeMin);
				 * logger.debug("RangeMax : "+rangeMax);
				 * logger.debug("For entity : "
				 * +e.getBlockingKey().getKey()+"\n");
				 */
				/*
				 * if ((rangeMax - rangeMin) > 2) { for (int k = 1; k < ei - 1;
				 * k++) { ranges.put(k, pbe); } Integer rangeMed =
				 * RangeTool.compute( Math.min(ei, nFreq - 2), Math.min(ei + 1,
				 * nFreq - 1), nFreq, bi, comptsPerReduceTask, bdm); for (int k
				 * = rangeMed; k < rangeMax - 1; k++) { ranges.put(k, pbe); } }
				 */
				
				for (Entry<Integer, PairBlocEntityIndexes> entry : ranges
						.entrySet()) {
					Integer r = entry.getKey();
					PairBlocEntityIndexes p = entry.getValue();
					PairRangeKey prk = new PairRangeKey(r, p.getBlockIndex(),
							p.getEntityIndex());
					
					result.put(prk, new EntityKeyPair(e, ei));
					
				}
			
				en.getEntityIndex()
				.replace(bi, en.getEntityIndex().get(bi) + 1);
			    
			}
		} 
	}

	@Override
	public String toString() {
		String result = "";
		for (Entry<PairRangeKey, EntityKeyPair> entry : this.result.entrySet()) {
			PairRangeKey key = entry.getKey();
			EntityKeyPair value = entry.getValue();
			result += "<" + key.toString() + " | " + value.toString() + ">\n";
		}
		return result;

	}

	public Enumeration getEn() {
		return en;
	}

	public void setEn(Enumeration en) {
		this.en = en;
	}

	public BlockDistributionMatrix getBdm() {
		return bdm;
	}

	public void setBdm(BlockDistributionMatrix bdm) {
		this.bdm = bdm;
	}

	public double getComptsPerReduceTask() {
		return comptsPerReduceTask;
	}

	public void setComptsPerReduceTask(double comptsPerReduceTask) {
		this.comptsPerReduceTask = comptsPerReduceTask;
	}

	public Map<PairRangeKey, EntityKeyPair> getResult() {
		return result;
	}

	public void setResult(Map<PairRangeKey, EntityKeyPair> result) {
		this.result = result;
	}

}
