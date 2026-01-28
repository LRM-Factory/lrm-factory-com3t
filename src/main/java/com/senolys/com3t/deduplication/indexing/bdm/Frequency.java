package com.senolys.com3t.deduplication.indexing.bdm;

/**
 * A frequency contains the number of times a same blocking key appears in a
 * partition. A frequency is deduced from a block itselft computed from the
 * partitionning post-Map.
 * 
 * @author Joffrey
 *
 */
public class Frequency {
	private Key key;
	private int blockNum;
	private int freq;

	public Frequency() {
		super();
	}

	public Frequency(Key key, int blockNum, int freq) {
		super();
		this.key = key;
		this.blockNum = blockNum;
		this.freq = freq;
	}

	@Override
	public String toString() {

		return "[" + key.getBlockingKey() + ", " + key.getPartitionNumber()
				+ ", " + freq + "]";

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

	public int getFreq() {
		return freq;
	}

	public void setFreq(int freq) {
		this.freq = freq;
	}
}
