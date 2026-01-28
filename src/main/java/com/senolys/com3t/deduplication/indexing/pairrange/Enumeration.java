package com.senolys.com3t.deduplication.indexing.pairrange;

import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import com.senolys.com3t.deduplication.indexing.bdm.BDMBlock;
import com.senolys.com3t.deduplication.indexing.bdm.BlockDistributionMatrix;
import com.senolys.com3t.deduplication.indexing.bdm.Pair;

/**
 * This class is dedicated to the initialization of the main process of
 * PairRange (Map Reduce). It reads the BDM to compute the entity indexes for a
 * specified partition. More practically this class will be used be the 2nd Map
 * process.
 * 
 * @author Joffrey
 *
 */
public class Enumeration {

	private Map<Integer, Integer> entityIndex;

	public Enumeration() {
		entityIndex = new HashMap<Integer, Integer>();
	}

	/**
	 * Refer to the first map_configure of Algorithm 2 in the paper. An entity
	 * index is computed for each blocking key stored in the BDM. This entity
	 * index is the frequency value computed in the first MR. At this time (of
	 * using this method), all entities from a block will have the same entity
	 * index but when the application will read each entity (see MapAction in
	 * Map2Action) that the indexes will be incremented to distinct each
	 * entities of a same blocking key.
	 * 
	 * @param partitionIndex
	 * @param bdm
	 */
	public void map_configure(Integer partitionIndex,
			BlockDistributionMatrix bdm) {
		int i = 0;
		for (Entry<BDMBlock, List<Pair>> entry : bdm.getRows().entrySet()) {
			entityIndex.put(i, 0);
			List<Pair> lp = entry.getValue();
			for (Iterator<Pair> iterator = lp.iterator(); iterator.hasNext();) {
				Pair p = iterator.next();
				if (p.getPartitionNumber() <= partitionIndex - 1) {
					entityIndex.put(entry.getKey().getBlockNum(),
							entityIndex.get(i) + p.getValue());
				}
			}
			i++;
		}
	}

	@Override
	public String toString() {
		String result = "";
		for (Entry<Integer, Integer> entry : entityIndex.entrySet()) {
			Integer key = entry.getKey();
			Integer value = entry.getValue();
			result += "Block : " + key + " | EntityIndex : " + value + "\n";
		}
		return result;

	}

	public Map<Integer, Integer> getEntityIndex() {
		return entityIndex;
	}

	public void setEntityIndex(Map<Integer, Integer> entityIndex) {
		this.entityIndex = entityIndex;
	}
}
