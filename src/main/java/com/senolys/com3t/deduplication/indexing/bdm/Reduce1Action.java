package com.senolys.com3t.deduplication.indexing.bdm;

import java.util.Iterator;
import java.util.List;

/**
 * Class dedicated to the Reduce process when generating the BDM
 * 
 * @author Joffrey
 *
 */
public class Reduce1Action {

	/**
	 * According to the algorithm, the reduce action takes as input a list of
	 * blocks generated form a single partition and output a set of frequencies
	 * by computing the values of the same blocking keys.
	 * 
	 * @param num
	 * @param partition
	 * @return
	 */
	public Frequencies Reduce(int num, List<ElemBlock> partition) {
		Frequencies freqs = new Frequencies();
		freqs.setNum(num);
		for (Iterator<ElemBlock> iterator = partition.iterator(); iterator
				.hasNext();) {
			ElemBlock block = iterator.next();
			int frequency = 0;
			for (Iterator<Elem> iterator2 = block.getBlock().iterator(); iterator2
					.hasNext();) {
				Elem e = iterator2.next();
				frequency += e.getValue();
			}
			if (frequency > 0) {
				Frequency f = new Frequency();
				f.setKey(block.getBlock().get(0).getKey());
				f.setBlockNum(block.getBlock().get(0).getKey()
						.getPartitionNumber());
				f.setFreq(frequency);
				freqs.getFrequencies().add(f);
			}
		}
		return freqs;
	}

}
