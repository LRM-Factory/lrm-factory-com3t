package com.senolys.com3t.deduplication.indexing.bdm;

/**
 * A pair correspond to a single combination <Partition,FrequencyOfBlockingKey>
 * in the BDM
 * 
 * @author Joffrey
 *
 */
public class Pair {

	public int partitionNumber;

	public int value;

	@Override
	public String toString() {

		return "(p:" + partitionNumber + ",v:" + value + ")";
	}

	public int getPartitionNumber() {
		return partitionNumber;
	}

	public void setPartitionNumber(int partitionNumber) {
		this.partitionNumber = partitionNumber;
	}

	public int getValue() {
		return value;
	}

	public void setValue(int value) {
		this.value = value;
	}

}
