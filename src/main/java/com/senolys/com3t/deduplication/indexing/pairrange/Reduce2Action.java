package com.senolys.com3t.deduplication.indexing.pairrange;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import com.senolys.com3t.deduplication.indexing.bdm.BlockDistributionMatrix;
import com.senolys.com3t.deduplication.model.Entity;
import com.senolys.com3t.deduplication.model.Pair;

/**
 * This class is dedicated to the 2nd Reduce Action of the process. See each
 * method for more details.
 * 
 * @author Joffrey
 *
 */
public class Reduce2Action {

	/**
	 * Identifier of the reducer (really useful ?)
	 */
	private Integer identifier;

	/**
	 * Block index to be processed. Indeed, after the partitionning at the
	 * middle of the 2nd MR process, the ranges (can have several for one
	 * entity) are sorted by the full key and grouped by the block index.
	 */
	private final Integer blockIndex;

	/**
	 * The Block Distribution Matrix
	 */
	private BlockDistributionMatrix bdm;

	/**
	 * Contains the number of pairs to be processed in one single reducer
	 */
	private double comptsPerReduceTask;

	/**
	 * After 2nd Map + Partitioniong, the couples entity/range are grouped (by
	 * full key then by block index) to be processed as Pairs in a reducer. So
	 * this object simply contains a block of several couples entity/range. Note
	 * that there can be many times the same entity involved in several
	 * entity/range.
	 */
	private List<RangeEntity> mapResults;

	@SuppressWarnings("removal")
	public Reduce2Action(Integer identifier, Integer blockIndex,
			BlockDistributionMatrix bdm, Integer nbReduceTask) {
		super();
		this.identifier = identifier;
		this.mapResults = new ArrayList<RangeEntity>();
		this.bdm = bdm;
		this.comptsPerReduceTask = new Double(bdm.nbPairs())
				/ new Double(nbReduceTask);
		this.blockIndex = blockIndex;
		
	}
	
	
	public List<Pair> process() {

		List<Pair> pairs = new ArrayList<Pair>();
		List<RangeEntity> buffer = new ArrayList<RangeEntity>();
		Integer nFreq = bdm.size(blockIndex);
		for (Iterator<RangeEntity> iterator = mapResults.iterator(); iterator
				.hasNext();) {
			RangeEntity r2 = iterator.next();
			Integer r2i = r2.getKey().getEntityIndex();
			Integer redInd = r2.getKey().getReduceIndex();
			for (Iterator<RangeEntity> iterator2 = buffer.iterator(); iterator2
					.hasNext();) {
				RangeEntity r1 = iterator2.next();
				Integer r1i = r1.getKey().getEntityIndex();
				Integer k = RangeTool.compute(r1i, r2i, nFreq, blockIndex,
						comptsPerReduceTask, bdm);
				if (k == redInd) {
					Entity e1 = r1.getE().getEntity();
					Entity e2 = r2.getE().getEntity();
					if(e1.getOrigin() == null || !e1.getOrigin().equals(e2.getOrigin())){
						Pair ep = new Pair(e1,e2);
						pairs.add(ep);
						//callback.getPairs().add(ep);
					}
				}else{
					if (k > redInd) {
						break;
					}
				}
			}
			buffer.add(r2);
		}
		return pairs;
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

	public List<RangeEntity> getMapResults() {
		return mapResults;
	}

	public void setMapResults(List<RangeEntity> mapResults) {
		this.mapResults = mapResults;
	}

	public Integer getIdentifier() {
		return identifier;
	}

	public void setIdentifier(Integer identifier) {
		this.identifier = identifier;
	}
}
