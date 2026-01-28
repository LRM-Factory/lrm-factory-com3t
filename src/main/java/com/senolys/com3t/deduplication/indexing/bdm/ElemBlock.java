package com.senolys.com3t.deduplication.indexing.bdm;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * An ElemBlock is a group of Elem generated from Map Action. So first a block
 * will contains Elem only from Partition. Then, the Partitionning will use each
 * ElemBlock to generate smaller blocks (i.e ElemBlock again) according this
 * time to blocking key equality.
 * 
 * @author Joffrey
 *
 */
public class ElemBlock {

	private List<Elem> block;

	public ElemBlock() {
		super();
		this.block = new ArrayList<Elem>();
	}

	public List<Elem> getBlock() {
		return block;
	}

	public void setBlock(List<Elem> block) {
		this.block = block;
	}

	@Override
	public String toString() {
		String result = "";
		for (Iterator<Elem> iterator = block.iterator(); iterator.hasNext();) {
			Elem elem = iterator.next();
			result += elem + "\n";
		}
		return result;
	}

}
