package com.senolys.com3t.deduplication.indexing.bdm;

/**
 * A BDMBlock is the identifier of each "row" of the BDM. It is composed of the
 * Blocking Key (here we re-use or Key object) and a (incrementally generated)
 * block id (Each unique blocking key creates a block). Each List of Pair (see
 * Pair) is linked to a BDMBlock that from the whole row of a BDM.
 * 
 * @author Joffrey
 *
 */
public class BDMBlock {

	private Key key;
	private int blockNum;

	public BDMBlock() {
		super();
	}

	public BDMBlock(Key key, int blockNum) {
		super();
		this.key = key;
		this.blockNum = blockNum;
	}

	@Override
	public String toString() {

		return key.getBlockingKey() + "," + blockNum;
	}

	public Key getKey() {
		return key;
	}

	public void setKey(Key key) {
		this.key = key;
	}

	public int getBlockNum() {
		return blockNum;
	}

	public void setBlockNum(int blockNum) {
		this.blockNum = blockNum;
	}

}
