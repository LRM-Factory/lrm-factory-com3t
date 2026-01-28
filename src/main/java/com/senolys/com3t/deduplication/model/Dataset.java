package com.senolys.com3t.deduplication.model;

import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.logging.Logger;

@SuppressWarnings("unused")
public class Dataset {
	
	private static final Logger logger = Logger.getLogger(Dataset.class.getName());

	private List<Entity> data = new ArrayList<Entity>();
	
	private LinkedList<String> matchingAttrs = new LinkedList<String>();
	
	private LinkedList<String> blockingAttrs = new LinkedList<String>();
	
	private int expectedNumberMap = 0;

	/**
	 * Note: be careful not to run it twice
	 * @throws IOException
	 */
	public void initialize() throws IOException {

		// to be overriden
	}

	public String clean(String dirty) {
		if (dirty != null) {
			char[] charfield = dirty.toCharArray();
			String clean = "";
			for (int i = 0; i < charfield.length; i++) {
				if (Character.isLetter(charfield[i])) {
                    clean += charfield[i];
                }else if(Character.isDigit(charfield[i])){
                    clean += charfield[i];
                }
			}
			return clean;
		} else
			return null;
	}

	public List<Entity> getData() {
		return data;
	}

	public void setData(List<Entity> data) {
		this.data = data;
	}

	public int getExpectedNumberMap() {
		return expectedNumberMap;
	}

	public void setExpectedNumberMap(int expectedNumberMap) {
		this.expectedNumberMap = expectedNumberMap;
	}

	public LinkedList<String> getMatchingAttrs() {
		return matchingAttrs;
	}

	public void setMatchingAttrs(LinkedList<String> matchingAttrs) {
		this.matchingAttrs = matchingAttrs;
	}

	public LinkedList<String> getBlockingAttrs() {
		return blockingAttrs;
	}

	public void setBlockingAttrs(LinkedList<String> blockingAttrs) {
		this.blockingAttrs = blockingAttrs;
	}
}
