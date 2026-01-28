package com.senolys.com3t.deduplication.indexing.pairrange;

import com.senolys.com3t.deduplication.model.Entity;

public class EntityPair {
	
	private Entity e1;
	
	private Entity e2;
	
	private int score;

	public EntityPair(Entity e1, Entity e2) {
		super();
		this.e1 = e1;
		this.e2 = e2;
		this.score = 0;
	}
	
	public String toString(){
		
		return "<"+e1.getKey()+":"+e2.getKey()+">";
	}

	public Entity getE1() {
		return e1;
	}

	public void setE1(Entity e1) {
		this.e1 = e1;
	}

	public Entity getE2() {
		return e2;
	}

	public void setE2(Entity e2) {
		this.e2 = e2;
	}

	public int getScore() {
		return score;
	}

	public void setScore(int score) {
		this.score = score;
	}
}
