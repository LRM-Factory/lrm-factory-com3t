package com.senolys.com3t.deduplication.indexing.pairrange;

/**
 * This object is the full object result of the 2nd Map phase. It's composed of
 * the full generated key of a selected range and the associated entity.
 * 
 * @author Joffrey
 *
 */
public class RangeEntity {

	private PairRangeKey key;

	private EntityKeyPair e;

	public RangeEntity(PairRangeKey key, EntityKeyPair e) {
		super();
		this.key = key;
		this.e = e;
	}

	@Override
	public String toString() {
		return this.key.toString() + " | " + e.toString();
	}

	public PairRangeKey getKey() {
		return key;
	}

	public void setKey(PairRangeKey key) {
		this.key = key;
	}

	public EntityKeyPair getE() {
		return e;
	}

	public void setE(EntityKeyPair e) {
		this.e = e;
	}
}
