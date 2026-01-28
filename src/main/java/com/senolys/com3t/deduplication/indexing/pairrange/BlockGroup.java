package com.senolys.com3t.deduplication.indexing.pairrange;

import java.util.ArrayList;
import java.util.List;

/**
 * A BlockGroup is used in the 2nd MR. It's a group of Entities with Full Key
 * (R,B,E) already grouped by <R,B>. A BlockGroup is intended to be processed by
 * the Reducer defined in the reduceIndex parameter of the class
 * 
 * @author Joffrey
 *
 */
public class BlockGroup {

	private Integer reduceIndex;

	private Integer blockIndex;

	private List<RangeEntity> entities;

	public BlockGroup(Integer reduceIndex, Integer blockIndex) {
		super();
		this.reduceIndex = reduceIndex;
		this.blockIndex = blockIndex;
		this.entities = new ArrayList<RangeEntity>();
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

	public List<RangeEntity> getEntities() {
		return entities;
	}

	public void setEntities(List<RangeEntity> entities) {
		this.entities = entities;
	}
}
