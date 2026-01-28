package com.senolys.com3t.deduplication.indexing.pairrange;

/**
 * This class is used to store a couple of Block index and Entity index. During
 * the 2nd Map, we compute the max and min ranges of each entities. To deal with
 * duplicate ranges values (because each range value match with a single
 * reducer), the map method uses a HashMap with the range as a key and this
 * class as value. Thus, when a range is computed, the full key <R,B,E> we be
 * easy to create with this object (which already contains the other values of
 * the key).
 * 
 * @author Joffrey
 *
 */
public class PairBlocEntityIndexes {

	private Integer blockIndex;

	private Integer entityIndex;

	public PairBlocEntityIndexes() {
		super();
	}

	public PairBlocEntityIndexes(Integer blockIndex, Integer entityIndex) {
		super();
		this.blockIndex = blockIndex;
		this.entityIndex = entityIndex;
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
