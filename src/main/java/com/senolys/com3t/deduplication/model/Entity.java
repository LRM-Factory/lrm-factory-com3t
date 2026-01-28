package com.senolys.com3t.deduplication.model;

import java.io.Serializable;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.Map;

@SuppressWarnings("serial")

public class Entity implements Serializable {

	private String name;
	
	private String key;
	
	private Map<String,String> attributes;
	
	private Map<Integer,String> candidateKeys;
	
	private String blockingKey;
	
	private LinkedList<String> keyAttributes;
	
	private LinkedList<String> matchingKeys;
	
	private String origin;

	public Entity() {
		this.attributes = new HashMap<String,String>();
		this.matchingKeys = new LinkedList<String>();
		this.candidateKeys = new HashMap<Integer,String>();
	}
	
	public Entity(String name) {
		this.name = name;
		//this.attributes = new ArrayList<Attribute>();
		this.attributes = new HashMap<String,String>();
		this.matchingKeys = new LinkedList<String>();
		this.candidateKeys = new HashMap<Integer,String>();
	}
	
	@Override
	public String toString(){
		return this.getKey() + this.getMatchingKeys();
	}
	
	public String getMatchingKey(){
		String result = "";
		for (Iterator<String> iterator = matchingKeys.iterator(); iterator.hasNext();) {
			String s = iterator.next();
			result += s;
		}
		return result;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getKey() {
		return key;
	}

	public void setKey(String key) {
		this.key = key;
	}

	public Map<String, String> getAttributes() {
		return attributes;
	}

	public void setAttributes(Map<String, String> attributes) {
		this.attributes = attributes;
	}
	
	public String getCandidateKey(int index) {
		return candidateKeys.get(index);
	}

	public Map<Integer, String> getCandidateKeys() {
		return candidateKeys;
	}

	public void setCandidateKeys(Map<Integer, String> candidateKeys) {
		this.candidateKeys = candidateKeys;
	}

	public String getBlockingKey() {
		return blockingKey;
	}

	public void setBlockingKey(String blockingKey) {
		this.blockingKey = blockingKey;
	}

	public LinkedList<String> getMatchingKeys() {
		return matchingKeys;
	}

	public void setMatchingKeys(LinkedList<String> matchingKeys) {
		this.matchingKeys = matchingKeys;
	}

	public String getOrigin() {
		return origin;
	}

	public void setOrigin(String origin) {
		this.origin = origin;
	}

	public LinkedList<String> getKeyAttributes() {
		return keyAttributes;
	}

	public void setKeyAttributes(LinkedList<String> keyAttributes) {
		this.keyAttributes = keyAttributes;
	}

}
