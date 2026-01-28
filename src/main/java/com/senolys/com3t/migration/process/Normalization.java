package com.senolys.com3t.migration.process;

import java.io.IOException;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.logging.Logger;
import java.util.stream.Collectors;

import com.senolys.com3t.deduplication.Deduplication;
import com.senolys.com3t.deduplication.model.Entity;
import com.senolys.com3t.deduplication.model.Pair;
import com.senolys.com3t.migration.model.out.MigrationEntity;
import com.senolys.com3t.migration.process.dataset.EntityResolutionDataset;

public class Normalization {
	
	private static final Logger logger = Logger.getLogger(Normalization.class.getName());
	
	private List<GroupOfEquivalence> groups = new ArrayList<GroupOfEquivalence>();
	
	private final Map<String,GroupOfEquivalence> linkToGroup = new HashMap<String,GroupOfEquivalence>();

	public void process(String type, List<MigrationEntity> entities,LinkedList<String> blcAttrs, LinkedList<String> matchAttrs, Boolean equality)
			throws IOException {

		EntityResolutionDataset dataset = new EntityResolutionDataset(
				type, entities, blcAttrs,
				matchAttrs);
		// TODO: pourquoi ici l'attribut "blockingKey" est égal à null alors que l'entité as un attribut blockingKeyWork
		// TODO: --> pas de manipulation dans initialize !
		logger.info("Starting Deduplication...");
		Deduplication dedup = new Deduplication(dataset);
		List<Pair> dedupResults = dedup.process(equality);
		//List<GroupOfEquivalence> entities = null;
		
		logger.info("Starting Fusion...");
		if(dedupResults != null){
			// fusion
			//fusion(records, dedupResults, type);
			
			groups.addAll((dedupResults.stream().map(pair -> {
				return fusion(pair, type);
			}).collect(Collectors.toList())));
			
			//dedupResults.parallelStream().forEach(pair -> fusion(pair, type));
		}
	}

	public GroupOfEquivalence fusion(Pair p, String type) {

		Entity e1 = p.getE1();
		Entity e2 = p.getE2();

		GroupOfEquivalence ge = null;
		if(linkToGroup.containsKey(e1.getKey())){
			ge = linkToGroup.get(e1.getKey());
		}else if(linkToGroup.containsKey(e2.getKey())){
			ge = linkToGroup.get(e2.getKey());
		}
		
		if(ge == null){
			
			String mergeIdentifier = clean((type+"eqmerge"+e1.getKey() + UUID.randomUUID()).replaceAll("[^A-Za-z]+", "").replaceAll("(\\r|\\n|\\t)", ""));
			ge = new GroupOfEquivalence(mergeIdentifier);
		}
		
		ge.getIdentifiers().add(e1.getKey());
		ge.getIdentifiers().add(e2.getKey());
		linkToGroup.put(e1.getKey(), ge);
		linkToGroup.put(e2.getKey(), ge);
		
		return ge;
	}
	
	public String clean(String dirty) {
		if (dirty != null) {
			char[] charfield = dirty.toCharArray();
			String clean = "";
			for (int i = 0; i < charfield.length; i++) {
				if (Character.isLetter(charfield[i])) {
                    String normalized = Normalizer.normalize(String.valueOf(Character.toLowerCase(charfield[i])), Normalizer.Form.NFD);
                    normalized = normalized.replaceAll("[\\p{InCombiningDiacriticalMarks}]", "");
                    clean += normalized;
                }else if(Character.isDigit(charfield[i])){
                    clean += charfield[i];
                }
			}
			return clean;
		} else
			return null;
	}

	public List<GroupOfEquivalence> getGroups() {
		return groups;
	}

	public void setGroups(List<GroupOfEquivalence> groups) {
		this.groups = groups;
	}
	
	
}
