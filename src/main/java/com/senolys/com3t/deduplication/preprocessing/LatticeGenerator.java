package com.senolys.com3t.deduplication.preprocessing;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Class that allow the generation of a lattice. The lattice is composed by all
 * non-duplicates combinations of string given as input and each level of the
 * lattice is generated according to a specific lenght of combination (from the
 * highest lenght to the lowest). Notice that the non-duplicate condition
 * concerns the object level of each input (e.g., if 'a' and 'b' are given, 'ab'
 * and 'ba' are considered as duplicates). Example : Given the terms 'aaa',
 * 'bbb', 'ccc', 'ddd'. The generator will return a lattice : 0=[{1=aaa, 2=bbb,
 * 3=ccc, 4=ddd}], 1=[{1=aaa, 2=bbb, 3=ccc}, {1=aaa, 2=bbb, 3=ddd}, {1=aaa,
 * 2=ccc, 3=ddd}, {1=bbb, 2=ccc, 3=ddd}], 2=[{1=aaa, 2=bbb}, {1=aaa, 2=ccc},
 * {1=aaa, 2=ddd}, {1=bbb, 2=ddd}, {1=ccc, 2=ddd}], 3=[{1=aaa}, {1=bbb},
 * {1=ccc}, {1=ddd}]
 * 
 * @author Joffrey
 *
 */
public class LatticeGenerator {

	private Lattice lattice;

	private List<String> perms;

	public LatticeGenerator() {
		this.lattice = new Lattice();
	}

	/**
	 * Method to generate the lattice. To ease the computation of all
	 * permutations and detection of duplicates, we use only the 'key' level of
	 * the map given as input and be bring back the correct values when
	 * generating the lattice.
	 */
	public void process(LinkedList<String> keys) {

		// Generating the String of item to permut
		String toPermut = "";
		for (Iterator<String> iterator = keys.iterator(); iterator
				.hasNext();) {
			String k = iterator.next();
			toPermut += String.valueOf(keys.indexOf(k)+1);
		}
		// For each level of the potential lattice
		for (int i = 0; i < toPermut.length(); i++) {
			generateAllKLength(toPermut.toCharArray(), toPermut.length() - i);
			Set<Integer> uniqSum = new HashSet<Integer>();
			LinkedList<Map<Integer, String>> poss = new LinkedList<Map<Integer, String>>();
			// for each permutations found (with lenght indexed on the level of lattice)
			for (Iterator<String> iterator = perms.iterator(); iterator
					.hasNext();) {
				String s = iterator.next();
				Map<Integer, String> dist = new HashMap<Integer, String>();
				int sum = 0;
				// for each character of the permutation
				for (int k = 0; k < s.length(); k++) {
					int indice = Integer.valueOf(s.substring(k, k + 1));
					dist.put(k + 1, keys.get(indice-1));
					sum += indice;
				}
				// We use the sum of integer from permutation to deal with non duplicates
				if (!uniqSum.contains(sum)) {
					poss.add(dist);
					uniqSum.add(sum);
				}
			}
			lattice.getData().put(i+1, poss);
		}
	}

	/**
	 * Generate all permutations of a given list of caracters according to a specified lenght)
	 * @param set
	 * @param k
	 */
	public void generateAllKLength(char[] set, int k) {
		this.perms = new ArrayList<String>();
		int n = set.length;
		generateAllKLengthRec(set, "", n, k);
	}

	public void generateAllKLengthRec(char[] set, String prefix, int n, int k) {
		if (k == 0) {
			if (!containsDuplicates(prefix)) {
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

	public List<String> getPerms() {
		return perms;
	}

	public void setPerms(List<String> perms) {
		this.perms = perms;
	}

	public Lattice getLattice() {
		return lattice;
	}

	public void setLattice(Lattice lattice) {
		this.lattice = lattice;
	}
}
