package com.senolys.com3t.deduplication.indexing;

import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

import com.senolys.com3t.deduplication.indexing.pairrange.Partition;
import com.senolys.com3t.deduplication.model.Entity;
import com.senolys.com3t.deduplication.model.Pair;

public class CartesianProduct implements Indexer{
	
	private static final Logger logger = Logger.getLogger(CartesianProduct.class.getName());
	
	private List<Partition> partitions = new ArrayList<Partition>();
	
	private List<Pair> pairs = new ArrayList<Pair>();


	@Override
	public void process() {
		
		List<Entity> li = partitions.get(0).getEntities();
		List<Entity> lj = partitions.get(0).getEntities();
		
		logger.info("Starting Cartesian Product...");
		
		li.stream().forEach(ei -> {
			lj.stream().forEach(ej -> {
				pairs.add(new Pair(ei,ej));
			});
		});
		
		logger.info("Cartesian Product generated "+pairs.size()+" pairs");
	}
	
	@Override
	public String toString() {
		return "CartesianProduct [" + partitions + "]";
	}

	@Override
	public void setIndex(int index) {
		// TODO Auto-generated method stub
	}
	
	@Override
	public void setPartitions(List<Partition> partitions) {
		this.partitions = partitions;
	}

	public List<Partition> getPartitions() {
		return partitions;
	}
	
	@Override
	public List<Pair> getPairs() {
		return pairs;
	}

	public void setPairs(List<Pair> pairs) {
		this.pairs = pairs;
	}

}
