package com.senolys.com3t.deduplication.preprocessing;

import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import com.senolys.com3t.deduplication.model.Entity;

public class EntityInitializer {

	private final Lattice lattice;

	public EntityInitializer(Lattice lattice) {
		this.lattice = lattice;
	}

	public void process(List<Entity> entities, int index) {
		entities.stream().forEach(e -> {
			e.getCandidateKeys().clear();
			Integer k = 1;
			// For each combination of key
			
			for (Iterator<Map<Integer, String>> iterator = lattice.getData().get(index).iterator(); iterator.hasNext();) {
				
				Map<Integer,String> data = iterator.next();
				String bk = "";
				// Get the attributes value (of the combinaison) to generate a candidate key
				for (Entry<Integer, String> entry : data.entrySet()) {
					
					String info = e.getAttributes().get(entry.getValue());
					bk += info;
					
					// Also use the loop to generate the Matching Key from "keys" parameter 
					/*for (Iterator<Key> iterator2 = keys.iterator(); iterator2
							.hasNext();) {
						Key key = (Key) iterator2.next();
						if(key.getName().equals(entry.getValue()) && key.getActivated() && !e.getMatchingKeys().contains(info)){
							if((e.getMatchingKeys().size()-keys.indexOf(key)) < 0){
								e.getMatchingKeys().addFirst(info);
							}else{
								e.getMatchingKeys().add(e.getMatchingKeys().size()-keys.indexOf(key), info);
							}
							break;
						}
					}*/
				}
				e.getCandidateKeys().put(k, bk);
				k++;
			}
		});
	}
}
