package com.senolys.com3t.deduplication.indexing.pairrange;

/**
 * This object corresponds to the full key generated for each ranges of each
 * entities in the 2nd Map process.
 * 
 * @author Joffrey
 *
 */
public class PairRangeKey {

	private Integer reduceIndex;

	private Integer blockIndex;

	private Integer entityIndex;

	public PairRangeKey() {
		super();
	}

	public PairRangeKey(Integer reduceIndex, Integer blockIndex,
			Integer entityIndex) {
		super();
		this.reduceIndex = reduceIndex;
		this.blockIndex = blockIndex;
		this.entityIndex = entityIndex;
	}

	@Override
	public String toString() {
		String result = "r:" + reduceIndex + ",";
		result += "b:" + blockIndex + ",";
		result += "e:" + entityIndex;
		return result;
	}

	public Integer getReduceIndex() {
		return reduceIndex;
	}

	public void setReduceIndex(Integer reduceIndex) {
		this.reduceIndex = reduceIndex;
	}

	public Integer getBlockIndex() {
		return blockIndex;
	}

	public void setBlockIndex(Integer blockIndex) {
		this.blockIndex = blockIndex;
	}

	public Integer getEntityIndex() {
		return entityIndex;
	}

	public void setEntityIndex(Integer entityIndex) {
		this.entityIndex = entityIndex;
	}
}
