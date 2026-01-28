package com.senolys.com3t.deduplication.indexing.bdm;

import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

/**
 * The block distribution matrix (BDM) is a b � m matrix that specifies the
 * number of entities of b blocks across m input partitions. It's the main
 * object to be generated in this package. It will be used later for Load
 * Balancing Blocking.
 * 
 * @author Joffrey
 *
 */
public class BlockDistributionMatrix {

	public Map<BDMBlock, List<Pair>> rows;
	public Map<Integer, BDMBlock> mapping;

	public BlockDistributionMatrix() {
		super();
		this.rows = new HashMap<BDMBlock, List<Pair>>();
		this.mapping = new HashMap<Integer, BDMBlock>();
	}
	
	public Integer blockIndex(String blockingKey){
		for (Entry<BDMBlock, List<com.senolys.com3t.deduplication.indexing.bdm.Pair>> entry : rows
				.entrySet()) {
			BDMBlock key = entry.getKey();
			if(key.getKey().getBlockingKey().equals(blockingKey)){
				return key.getBlockNum();
			}	
		}
		return null;
	}
	
	public Integer size(Integer blockIndex){
		int result = 0;
		List<Pair> pairs = rows.get(mapping.get(blockIndex));
		for (Iterator<Pair> iterator = pairs.iterator(); iterator.hasNext();) {
			Pair pair = iterator.next();
			result += pair.getValue();
		}
		return result;
	}
	
	public Integer nbPairs(){
		Integer accum = 0;
		for (Entry<BDMBlock, List<Pair>> entry : rows.entrySet()) {
			List<Pair> pairs = entry.getValue();
			int compt = 0;
			for (Iterator<Pair> iterator = pairs.iterator(); iterator.hasNext();) {
				Pair p = iterator.next();
				compt += p.getValue();
			}
			accum += compt * (compt - 1);
		}
		return accum / 2;
	}
	
	@Override
	public String toString() {
		String result = "\nBlock Distribution Matrix :\n";
		for (Entry<BDMBlock, List<Pair>> entry : rows.entrySet()) {
			result += entry.getKey().toString() + "| ";
			for (Iterator<?> iterator = entry.getValue().iterator(); iterator
					.hasNext();) {
				Pair p = (Pair) iterator.next();
				result += p.toString();
			}
			result += "\n";
		}
		return result;
	}

	public Map<BDMBlock, List<Pair>> getRows() {
		return rows;
	}

	public void setRows(Map<BDMBlock, List<Pair>> rows) {
		this.rows = rows;
	}

	public Map<Integer, BDMBlock> getMapping() {
		return mapping;
	}

	public void setMapping(Map<Integer, BDMBlock> mapping) {
		this.mapping = mapping;
	}
}
