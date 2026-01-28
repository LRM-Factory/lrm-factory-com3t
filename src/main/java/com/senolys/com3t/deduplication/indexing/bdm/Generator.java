package com.senolys.com3t.deduplication.indexing.bdm;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;


/**
 * Refer to the Algorithm of generating a Block Distribution Matrix Paper
 * LoadBalancing2011, Figure 4
 * 
 * @author Joffrey
 *
 */
public class Generator {

	// For Map (as much as partition there are)
	List<ElemBlock> allMapResult;

	// After the partitionning
	Map<Integer, List<ElemBlock>> partitionning;
	
	// After the reduce  (as much as partition there are)
	List<Frequencies> freqList;
	
	// the result
	BlockDistributionMatrix bdm;

	public Generator() {
		super();
		this.allMapResult = new ArrayList<ElemBlock>();
		this.partitionning = new HashMap<Integer, List<ElemBlock>>();
		this.freqList = new ArrayList<Frequencies>();
		this.bdm = new BlockDistributionMatrix();
	}

	// Once All Map are done, let's do the partitionning
	// Divide each ElemBlock into smaller blocks
	public void partitionning() {
		//BasicConfigurator.configure();
		Map<String, Integer> cache = new HashMap<String, Integer>();
		for (Iterator<ElemBlock> iterator = allMapResult.iterator(); iterator
				.hasNext();) {
			ElemBlock elemBlock = iterator.next();
			for (Iterator<Elem> iterator2 = elemBlock.getBlock().iterator(); iterator2
					.hasNext();) {
				Elem elem = iterator2.next();
				String key = elem.getKey().toString();
				int pn = elem.getKey().getPartitionNumber();
				if (!partitionning.containsKey(pn)) {
					partitionning.put(pn, new ArrayList<ElemBlock>());
				}
				if (!cache.containsKey(key)) {
					ElemBlock eb = new ElemBlock();
					eb.getBlock().add(elem);
					partitionning.get(pn).add(eb);
					cache.put(elem.getKey().toString(), partitionning.get(pn)
							.size() - 1);
				} else {
					partitionning.get(pn).get(cache.get(key)).getBlock()
							.add(elem);
				}
			}
		}
	}
	
	public void generateBDM(){
		Map<String,BDMBlock> cache = new HashMap<String,BDMBlock>();
		int compt = 0;
		
		for (Iterator<Frequencies> iterator = freqList.iterator(); iterator.hasNext();) {
			Frequencies freqs = iterator.next();
			
			/*for (Iterator<Frequency> iterator2 = freqs.getFrequencies().iterator(); iterator2
					.hasNext();) {
				Frequency f = (Frequency) iterator2.next();
			}*/
			for (Iterator<Frequency> iterator2 = freqs.getFrequencies().iterator(); iterator2
					.hasNext();) {
				Frequency f = iterator2.next();
				Pair p = new Pair();
				p.setPartitionNumber(f.getKey().getPartitionNumber());
				p.setValue(f.getFreq());
				String bbKey = f.getKey().getBlockingKey();
				if(cache.containsKey(bbKey)){
					bdm.getRows().get(cache.get(bbKey)).add(p);
				}
				else{
					BDMBlock bb = null;
					bb = new BDMBlock(f.getKey(),compt);
					cache.put(bbKey, bb);
					List<Pair> pairs = new ArrayList<Pair>();
					pairs.add(p);
					bdm.getMapping().put(bb.getBlockNum(), bb);
					bdm.getRows().put(bb, pairs);
					compt++;
				}
			}
		}
	}
	
	

	public List<ElemBlock> getAllMapResult() {
		return allMapResult;
	}

	public void setAllMapResult(List<ElemBlock> allMapResult) {
		this.allMapResult = allMapResult;
	}

	public Map<Integer, List<ElemBlock>> getPartitionning() {
		return partitionning;
	}

	public void setPartitionning(Map<Integer, List<ElemBlock>> partitionning) {
		this.partitionning = partitionning;
	}

	public List<Frequencies> getFreqList() {
		return freqList;
	}

	public void setFreqList(List<Frequencies> freqList) {
		this.freqList = freqList;
	}

	public BlockDistributionMatrix getBdm() {
		return bdm;
	}

	public void setBdm(BlockDistributionMatrix bdm) {
		this.bdm = bdm;
	}
}
