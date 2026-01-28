package com.senolys.com3t.deduplication.indexing.pairrange;

import java.util.ArrayList;
import java.util.List;

import com.senolys.com3t.deduplication.model.Entity;

/**
 * A parition is a list of entity. To implement a Map Reduce process and work
 * with distributed computing, a dataset of entity have to be splitted in
 * several partitions at the beginning of the process.
 * 
 * @author Joffrey
 *
 */
public class Partition {

	private int number;

	private List<Entity> entities;

	public Partition() {
		super();
		this.entities = new ArrayList<Entity>();
	}
	
	@Override
	public String toString() {
		return "[" + entities + "]";
	}

	public Partition(int number) {
		super();
		this.entities = new ArrayList<Entity>();
		this.number = number;
	}

	public int getNumber() {
		return number;
	}

	public void setNumber(int number) {
		this.number = number;
	}

	public List<Entity> getEntities() {
		return entities;
	}

	public void setEntities(List<Entity> entities) {
		this.entities = entities;
	}
}
