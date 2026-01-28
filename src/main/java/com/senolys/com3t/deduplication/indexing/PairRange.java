package com.senolys.com3t.deduplication.indexing;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.logging.Logger;
import java.util.stream.Collectors;

import com.senolys.com3t.deduplication.indexing.bdm.ElemBlock;
import com.senolys.com3t.deduplication.indexing.bdm.Generator;
import com.senolys.com3t.deduplication.indexing.bdm.Map1Action;
import com.senolys.com3t.deduplication.indexing.bdm.Reduce1Action;
import com.senolys.com3t.deduplication.indexing.pairrange.BlockGroup;
import com.senolys.com3t.deduplication.indexing.pairrange.EntityKeyPair;
import com.senolys.com3t.deduplication.indexing.pairrange.Enumeration;
import com.senolys.com3t.deduplication.indexing.pairrange.Map2Action;
import com.senolys.com3t.deduplication.indexing.pairrange.PairRangeKey;
import com.senolys.com3t.deduplication.indexing.pairrange.Partition;
import com.senolys.com3t.deduplication.indexing.pairrange.RangeEntity;
import com.senolys.com3t.deduplication.indexing.pairrange.Reduce2Action;
import com.senolys.com3t.deduplication.model.Pair;

/**
 * This is the "Main" class for launching a Pair Range strategy.
 * 
 * @author Joffrey
 *
 */
public class PairRange implements Indexer{
	
	private static final Logger logger = Logger.getLogger(PairRange.class.getName());

	private List<Partition> partitions;

	private List<RangeEntity> mapResults;
	
	//private Map<String, Pair> pairs;
	
	private List<Pair> pairs;
	
	private int index;
	
	/*private int cnt = 0;
	
	private long startTime;
	
	private int cmpt = 0;*/
	
	private int nbBlocks = 0;

	public PairRange() {
		this.mapResults = new ArrayList<RangeEntity>();
		//this.pairs = new HashMap<String, Pair>();
		this.pairs = new ArrayList<Pair>();
		this.partitions = new ArrayList<Partition>();
	}

	public void process() {
		//startTime = System.currentTimeMillis();
		Generator gen = new Generator();
		
		logger.info("Starting First Map...");
		Map1Action ma = new Map1Action();
		for (Iterator<Partition> iterator = partitions.iterator(); iterator
				.hasNext();) {
			Partition p = iterator.next();
			gen.getAllMapResult().add(ma.MapAction(p));
		}

		logger.info("Starting First Partitionning...");
		gen.partitionning();

		logger.info("Starting First Reduce...");
		Reduce1Action ra = new Reduce1Action();
		int compt = 0;
		for (Entry<Integer, List<ElemBlock>> entry : gen.getPartitionning()
				.entrySet()) {
			gen.getFreqList().add(ra.Reduce(compt, entry.getValue()));
		}

		logger.info("Starting Generating the BDM...");
		gen.generateBDM();

		logger.info("Starting Second Map...");
		for (Iterator<Partition> iterator = partitions.iterator(); iterator
				.hasNext();) {
			Partition p = iterator.next();
			Enumeration e = new Enumeration();
			e.map_configure(p.getNumber(), gen.getBdm());
			Map2Action ma2 = new Map2Action(e, gen.getBdm(), index);
			
			p.getEntities().stream().forEach(entity -> ma2.MapAction(entity));
			/*for (Iterator<Entity> iterator2 = p.getEntities().iterator(); iterator2
					.hasNext();) {

				Entity ent = (Entity) iterator2.next();
				ma2.MapAction(ent);
			}*/
			for (Entry<PairRangeKey, EntityKeyPair> entry : ma2.getResult()
					.entrySet()) {
				PairRangeKey key = entry.getKey();
				EntityKeyPair value = entry.getValue();
				mapResults.add(new RangeEntity(key, value));
			}
		}

		logger.info("Starting Second Partitionning...");
		this.partitionning();
		
		logger.info("Starting Second Reduce...");
		Map<String, BlockGroup> toReduce = new HashMap<String, BlockGroup>();
		for (Iterator<RangeEntity> iterator = mapResults.iterator(); iterator
				.hasNext();) {
			RangeEntity re = iterator.next();
			String key = re.getKey().getReduceIndex() +""+ re.getKey().getBlockIndex();
			BlockGroup bg;
			if (!toReduce.containsKey(key)) {
				bg = new BlockGroup(re.getKey().getReduceIndex(), re.getKey()
						.getBlockIndex());
				toReduce.put(key, bg);
			} else {
				bg = toReduce.get(key);
			}
			bg.getEntities().add(re);
		}

		nbBlocks = toReduce.size();
		logger.info("Processing Reduce of "+nbBlocks+" blocks...");
		
		logger.info("Creating reducers...");
		List<Reduce2Action> reducers = new ArrayList<Reduce2Action>();
		for (Entry<String, BlockGroup> entry : toReduce.entrySet()) {
			BlockGroup bg = entry.getValue();
			Reduce2Action reducer = new Reduce2Action(bg.getReduceIndex(),
					bg.getBlockIndex(), gen.getBdm(), index);
			reducer.getMapResults().addAll(bg.getEntities());
			reducers.add(reducer);
			
		}
		
		logger.info("Start reducing...");
		// Launch the distributed reduce task
		List<List<Pair>> result = reducers.stream().map(reducer -> {
				return reducer.process();
		}).collect(Collectors.toList());

		// Consolidate the pair generated
		logger.info("Consolidate pairs...");
		for (Iterator<List<Pair>> iterator = result.iterator(); iterator.hasNext();) {
			List<Pair> list = iterator.next();
			this.pairs.addAll(list);
		}

	}

	private void partitionning() {
		Comparator<RangeEntity> comparator = new Comparator<RangeEntity>() {
			public int compare(RangeEntity o1, RangeEntity o2) {
				//logger.debug("Compare r1 : "+o1.getKey().getReduceIndex()+" | "+o1.getKey().getBlockIndex()+" | "+o1.getKey().getEntityIndex() );
				//logger.debug("With r2 : "+o2.getKey().getReduceIndex()+" | "+o2.getKey().getBlockIndex()+" | "+o2.getKey().getEntityIndex() );
				Integer i1 = Integer.valueOf(o1.getKey()
						.getReduceIndex()
						+ ""
						+ o1.getKey().getBlockIndex()
						+ o1.getKey().getEntityIndex());
				Integer i2 = Integer.valueOf(o2.getKey()
						.getReduceIndex()
						+ ""
						+ o2.getKey().getBlockIndex()
						+ o2.getKey().getEntityIndex());
				return i1 - i2;
			}
		};

		Collections.sort(mapResults, comparator);
	}
	
	/*public void callBack(Object result) {
		++cnt;
		DecimalFormat df = new DecimalFormat("#.00");
		Double full = new Double(nbBlocks);
		Double mult = new Double("100") * new Double(cnt);
		Double percent = mult/full;
		if(cmpt == nbBlocks/10){
			cmpt = 0;
		}
		cmpt++;
	}*/

	@Override
	public String toString() {
		String result = "";
		for (Iterator<RangeEntity> iterator = mapResults.iterator(); iterator
				.hasNext();) {
			RangeEntity rangeEntity = iterator.next();
			result += rangeEntity.toString() + "\n";
		}
		return result;
	}

	public List<RangeEntity> getMapResults() {
		return mapResults;
	}

	public void setMapResults(List<RangeEntity> mapResults) {
		this.mapResults = mapResults;
	}

	public List<Partition> getPartitions() {
		return partitions;
	}

	public void setPartitions(List<Partition> partitions) {
		this.partitions = partitions;
	}

	public List<Pair> getPairs() {
		return pairs;
	}

	public void setPairs(List<Pair> pairs) {
		this.pairs = pairs;
	}

	public int getIndex() {
		return index;
	}

	public void setIndex(int index) {
		this.index = index;
	}

}
