package com.senolys.com3t.deduplication.indexing.bdm;

import java.util.Iterator;

import com.senolys.com3t.deduplication.indexing.pairrange.Partition;
import com.senolys.com3t.deduplication.model.Entity;

/**
 * Class dedicated to the Map process when generating the BDM
 * 
 * @author Joffrey
 *
 */
public class Map1Action {

	private int index;

	/**
	 * Generate for a single partition, a set of Pair<Key;Value> where the Key
	 * is a concatenation of the blocking key and the partition number and the
	 * Value is 1. The full process will involve many partitions where each one
	 * will be processed by a (distributed) Map action.
	 * 
	 * @param partition
	 */
	public ElemBlock MapAction(Partition partition) {

		ElemBlock mapResult = new ElemBlock();
		for (Iterator<Entity> iterator = partition.getEntities().iterator(); iterator
				.hasNext();) {
			Entity e = iterator.next();
			
			mapResult.getBlock().add(
					new Elem(new Key(e.getBlockingKey(), partition.getNumber()),
							1));
		}
		return mapResult;
	}

	public int getIndex() {
		return index;
	}

	public void setIndex(int index) {
		this.index = index;
	}

}
