package com.senolys.com3t.deduplication.indexing.bdm;

/**
 * A Key is the combinaison of a blocking key and a value. We use this
 * combinaison (and not just the blocking key) to deal with distributed
 * computing and partitions. Indeed, the entity are separated in several
 * partitions and to keep a link between each entity and its partition, we add a
 * parition number in (i.e. entity) its key.
 * 
 * @author Joffrey
 *
 */
public class Key {

	public String blockingKey;

	public int partitionNumber;

	public Key(String blockingKey, int partitionNumber) {
		super();
		this.blockingKey = blockingKey;
		this.partitionNumber = partitionNumber;
	}

	public Key() {

	}

	@Override
	public String toString() {
		return blockingKey + partitionNumber;

	}

	public String getBlockingKey() {
		return blockingKey;
	}

	public void setBlockingKey(String blockingKey) {
		this.blockingKey = blockingKey;
	}

	public int getPartitionNumber() {
		return partitionNumber;
	}

	public void setPartitionNumber(int partitionNumber) {
		this.partitionNumber = partitionNumber;
	}

}
