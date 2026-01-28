package com.senolys.com3t.deduplication.indexing.bdm;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * Frequencies store several object "frequency" according to a partition number.
 * 
 * @author Joffrey
 *
 */
public class Frequencies {

	private int num;

	private List<Frequency> frequencies;

	public Frequencies() {
		super();
		frequencies = new ArrayList<Frequency>();
	}

	public int getNum() {
		return num;
	}

	public void setNum(int num) {
		this.num = num;
	}

	@Override
	public String toString() {
		String result = "";
		for (Iterator<Frequency> iterator = frequencies.iterator(); iterator
				.hasNext();) {
			Frequency frequency = iterator.next();
			result += frequency.toString() + "\n";
		}
		return result;
	}

	public List<Frequency> getFrequencies() {
		return frequencies;
	}

	public void setFrequencies(List<Frequency> frequencies) {
		this.frequencies = frequencies;
	}
}
