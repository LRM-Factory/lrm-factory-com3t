package com.senolys.com3t.deduplication.preprocessing;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.logging.Logger;

import com.senolys.com3t.deduplication.model.Entity;

/**
 * Preprocessing based on the BILBOH approach
 * 
 * @author Joffrey
 *
 */
public class BilbohPreProcessing implements Preprocessor {

	@SuppressWarnings("unused")
	private static final Logger logger = Logger.getLogger(BilbohPreProcessing.class
			.getName());

	private Map<Integer, List<Entity>> dataset;

	public BilbohPreProcessing() {
		dataset = new HashMap<Integer, List<Entity>>();
	}
	
	

	@Override
	public String toString() {
		return "BilbohPreProcessing "+ dataset;
	}


	@SuppressWarnings({ "removal", "unused" })
	public Integer process(List<Entity> entities, LinkedList<String> keys) {

		Integer finalCombination = 0;
		Double saveHMean = new Double(0);
		Analysis analysis = new Analysis();
		LatticeGenerator lg = new LatticeGenerator();
		lg.process(keys); // Generate the lattice
		//logger.info("Generation of lattice combinations :");
		//logger.info(lg.getLattice().getData().toString());
		// for each level of the lattice
		for (int index = 1; index <= keys.size(); index++) {
			dataset.put(index, new ArrayList<Entity>());
			//logger.info("Level : " + index);
			//logger.info("Combinations : "+ lg.getLattice().getData().get(index));
			EntityInitializer ei = new EntityInitializer(lg.getLattice());
			ei.process(entities, index);
			Double save = new Double(0);
			int bestCombination = 0;
			int limit = lg.getLattice().getData().get(index).size();
			//logger.info("Nb max combinations : " + limit);
			// for each combination of the level
			for (int i = 1; i <= limit; i++) {
				//logger.info("Combination : "+ lg.getLattice().getData().get(index).get(i - 1));
				Clusterization cl = new Clusterization();
				cl.process(entities, i);
				Statistic st = analysis.process(cl.getPairs());
				//logger.info("Min number of pair in block: " + st.getMin());
				//logger.info("Max number of pair in block: " + st.getMax());
				//logger.info("Average number of pair in block: " + st.getAvs());
				//logger.info("Harmonic mean : " + st.getHarm());
				//logger.info("Histo : ");
				for (Entry<Integer, Integer> entry : st.getSubFrequencies()
						.entrySet()) {
					Integer key = entry.getKey();
					Integer value = entry.getValue();
					//logger.info("(f:" + key + ";" + value + ")");
				}
				if (save.compareTo(st.getHarm()) < 0) {
					save = st.getHarm();
					bestCombination = i;
				}
			}
			if (bestCombination > 0) {

				// temporary and arbitrary.. among all the best combinations of
				// different index, we keep the one which has the highest Hmean.
				if (saveHMean.compareTo(save) < 0) {
					saveHMean = save;
					finalCombination = bestCombination;
				}

				/*logger.info("The selected combination (based on Harmonic Mean) at index "
						+ index
						+ " : "
						+ lg.getLattice().getData().get(index)
								.get(bestCombination - 1));*/
			} else {
				/*logger.info("Using default combination (not enouth data) at index "
						+ index
						+ " : "
						+ lg.getLattice().getData());*/
			}
			// consolidation
			for (Iterator<Entity> iterator = entities.iterator(); iterator
					.hasNext();) {
				Entity e = iterator.next();
				
				
				for (Entry<Integer, String> entry : e.getCandidateKeys()
						.entrySet()) {
					Integer key = entry.getKey();
					String value = entry.getValue();
					if (key == bestCombination) {
						e.setBlockingKey(value);
					}
				}
				dataset.get(index).add(e);
			}
		}
		return finalCombination;
	}

	public Map<Integer, List<Entity>> getDataset() {
		return dataset;
	}

	public void setDataset(Map<Integer, List<Entity>> dataset) {
		this.dataset = dataset;
	}
}
