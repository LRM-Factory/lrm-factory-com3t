package com.senolys.com3t.deduplication.indexing.bdm;

/**
 * An Elem is used for the Map process. It will contain an affectation of a
 * Blocking key (combined with partition number) to its initial value.
 * 
 * @author Joffrey
 *
 */
public class Elem {

	public Key key = new Key();

	public int value;

	public Elem(Key key, int value) {
		super();
		this.key = key;
		this.value = value;
	}

	@Override
	public String toString() {
		return key + ":" + value;
	}

	public Key getKey() {
		return key;
	}

	public void setKey(Key key) {
		this.key = key;
	}

	public int getValue() {
		return value;
	}

	public void setValue(int value) {
		this.value = value;
	}
}
