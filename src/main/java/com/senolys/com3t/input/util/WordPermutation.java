package com.senolys.com3t.input.util;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.StringTokenizer;

public class WordPermutation {
	
	private HashSet<String> permutations;
	
	private HashSet<String> perms;
	
	private Map<String,String> storage;
	
	private Integer base = 1;
	
	private Integer limit = 3;
	
	public WordPermutation() {
		super();
	}

	public WordPermutation(Integer base, Integer limit) {
		super();
		this.base = base;
		this.limit = limit;
	}

	public void process(String data){
		tokenizeWords(data);
		generatePermutations();
		compute();
	}
	
	public void compute(){
		this.permutations = new HashSet<String>();
		for (Iterator<String> iterator = perms.iterator(); iterator.hasNext();) {
			String s = iterator.next();
			String res = "";
			for(int i = 0; i < s.length(); i++){
				res += storage.get(String.valueOf(s.toCharArray()[i]));
				res += " ";
			}
			res = res;
			permutations.add(res);
		}
	}
	
	public void tokenizeWords(String data){
		this.storage = new HashMap<String,String>();
		StringTokenizer tokenizer = new StringTokenizer(data, " \t\n\r\f,:;?![]'\"");
		if(tokenizer.countTokens() <= 20){
			int i = 0;
			while(tokenizer.hasMoreTokens()){
				storage.put(String.valueOf(i), tokenizer.nextToken());
				i++;
			}
		}
	}
	
	/*public void tokenizeWords(String data){
		this.storage = new HashMap<String,String>();
		String [] tokens = data.split("\\s+");
		if(tokens.length <= 20){
			int i = 0;
	        for(String s:tokens){
	        	storage.put(String.valueOf(i), s);
	        	i++;
	        }
		}
	}*/
	
	public void generatePermutations(){
		this.perms = new HashSet<String>();
		String concat = "";
		for (Iterator<String> iterator = storage.keySet().iterator(); iterator.hasNext();) {
			concat = concat + iterator.next();
		}
		if(concat.length() > base-1){
			for(int i = base; i <= limit; i++){
				generateAllKLength(concat.toCharArray(), i);
			}
		}	
	}
	
	/**
	 * Generate all permutations of a given list of caracters according to a specified lenght)
	 * @param set
	 * @param k
	 */
	public void generateAllKLength(char[] set, int k) {
		int n = set.length;
		generateAllKLengthRec(set, "", n, k);
	}

	public void generateAllKLengthRec(char[] set, String prefix, int n, int k) {
		if (k == 0) {
			if (!containsDuplicates(prefix) && goodOrder(prefix)) {
				perms.add(prefix);
			}
			return;
		}
		for (int i = 0; i < n; ++i) {
			String newPrefix = prefix + set[i];
			generateAllKLengthRec(set, newPrefix, n, k - 1);
		}
	}

	/**
	 * Method which test if a string contains duplicates characters.
	 * @param s
	 * @return
	 */
	public boolean containsDuplicates(String s) {
		char[] chars = s.toCharArray();
		Map<Character, Integer> index = new HashMap<Character, Integer>();
		for (int i = 0; i < chars.length; i++) {
			if (index.containsKey(chars[i])) {
				if (index.get(chars[i]) > 0) {
					return true;
				} else {
					index.put(chars[i], index.get(chars[i]) + 1);
				}
			} else {
				index.put(chars[i], 1);
			}
		}
		return false;
	}
	
	public boolean goodOrder(String s){
		char[] chars = s.toCharArray();
		for (int i = 0; i < chars.length -1; i++) {
			if (Integer.valueOf(chars[i]) + 1 != Integer.valueOf(chars[i+1])) {
				return false;
			}
		}
		return true;
	}

	@Override
	public String toString() {
		return "WordPermutation [permutations=" + permutations + "]";
	}

	public HashSet<String> getPermutations() {
		return permutations;
	}

	public void setPermutations(HashSet<String> permutations) {
		this.permutations = permutations;
	}

	public Integer getBase() {
		return base;
	}

	public void setBase(Integer base) {
		this.base = base;
	}

	public Integer getLimit() {
		return limit;
	}

	public void setLimit(Integer limit) {
		this.limit = limit;
	}

	public Map<String, String> getStorage() {
		return storage;
	}

	public void setStorage(Map<String, String> storage) {
		this.storage = storage;
	}

	public HashSet<String> getPerms() {
		return perms;
	}

	public void setPerms(HashSet<String> perms) {
		this.perms = perms;
	}
}
