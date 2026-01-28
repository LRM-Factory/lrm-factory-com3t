package com.senolys.com3t.deduplication.decision;

import info.debatty.java.stringsimilarity.JaroWinkler;
import info.debatty.java.stringsimilarity.NGram;
import info.debatty.java.stringsimilarity.NormalizedLevenshtein;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.logging.Logger;
import java.util.stream.Collectors;

import com.senolys.com3t.deduplication.model.Pair;

@SuppressWarnings({"removal","unused"})
public class StringSimilarityMatcher implements Matcher {

	private static final Logger logger = Logger
			.getLogger(StringSimilarityMatcher.class.getName());

	private Double threasholdJaro = new Double("0.90");
	
	private Double threasholdLevenshtein = new Double("0.75");
	
	private final Double threasholdNGram = new Double("0.85");
	
	private final JaroWinkler jaro = new JaroWinkler();
	
	private final NormalizedLevenshtein levenshtein = new NormalizedLevenshtein();
	
	private final NGram ngram = new NGram(4);
	
	private Set<String> visited = new HashSet<String>();

	private List<Pair> pairs;

	public StringSimilarityMatcher() {
		super();
		this.pairs = new ArrayList<Pair>();
		
	}

	public void process(List<Pair> toProcess, Boolean equality) {
		logger.info("############");
		logger.info("Matching...");
		logger.info("Nb pairs before: " + toProcess.size());

		// This test may requires high time processing

		List<Pair> result = toProcess
				.stream()
				.filter(pair -> {

					String keyVisited1 = pair.getE1().getKey()+pair.getE2().getKey();
					String keyVisited2 = pair.getE2().getKey()+pair.getE1().getKey();
					if(visited.contains(keyVisited1) || visited.contains(keyVisited2)){
						return false;
					}
					
					Double scoreJaro = new Double(0);
					//Double scoreLevenshtein = new Double(0);
					//Double scoreNGram = new Double(0);
					
					
					String mk1 = "";
					String mk2 = "";

					for (Iterator<String> iterator = pair.getE1()
							.getMatchingKeys().iterator(); iterator.hasNext();) {
						mk1 += iterator.next();
					}
					for (Iterator<String> iterator = pair.getE2()
							.getMatchingKeys().iterator(); iterator.hasNext();) {
						mk2 += iterator.next();
					}
					if (mk1.equals("") || mk2.equals("") || pair.getE1().getKey().equals(pair.getE2().getKey())) {
						return false;
					}
					
					if(equality){
						return mk1.equals(mk2);
					}else{
						
						// Do not consider case when compairing
						mk1 = mk1.toLowerCase();
						mk2 = mk2.toLowerCase();
						
						try {
							//System.out.println("Compare "+mk1+" || "+mk2);
							scoreJaro = jaro.similarity(mk1, mk2);
							//scoreLevenshtein = levenshtein.similarity(mk1, mk2);
							//scoreNGram = ngram.distance(mk1, mk2);
							pair.setScore(scoreJaro);
						} catch (java.lang.NullPointerException e) {
							//logger.info("Mk1: " + mk1);
							//logger.info("Mk2: " + mk2);
							//System.out.println("Errroorr "+mk1+" || "+mk2);
							return false;
						}
						
						Boolean okJaro = false;
						//Boolean okLevenshtein = false;
						//Boolean okNGram = false;
	
						int retval1 = scoreJaro.compareTo(threasholdJaro);
						if (retval1 > 0) {
							okJaro = true;
						}
						
						/*int retval2 = scoreLevenshtein.compareTo(threasholdLevenshtein);
						if (retval2 > 0 ) {
							okLevenshtein = true;
						}*/
						
						/*int retval3 = scoreNGram.compareTo(threasholdNGram);
						if (retval3 > 0 ) {
							okNGram = true;
						}*/
						
						//if(okJaro && okLevenshtein && okNGram){
						if(okJaro){
							visited.add(keyVisited1);
							visited.add(keyVisited2);
							return true;
						}else{
							return false;
						}
					}
					
					
					
				}).collect(Collectors.toList());

		this.pairs.addAll(result);

		logger.info("Nb pairs after: " + result.size());
	}

	

	public Double getThreasholdJaro() {
		return threasholdJaro;
	}

	public void setThreasholdJaro(Double threasholdJaro) {
		this.threasholdJaro = threasholdJaro;
	}

	public Double getThreasholdLevenshtein() {
		return threasholdLevenshtein;
	}

	public void setThreasholdLevenshtein(Double threasholdLevenshtein) {
		this.threasholdLevenshtein = threasholdLevenshtein;
	}

	public List<Pair> getPairs() {
		return pairs;
	}

	public void setPairs(List<Pair> pairs) {
		this.pairs = pairs;
	}

	public Set<String> getVisited() {
		return visited;
	}

	public void setVisited(Set<String> visited) {
		this.visited = visited;
	}
}
