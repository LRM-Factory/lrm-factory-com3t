package com.senolys.com3t.deduplication.model;

@SuppressWarnings("removal")
public class Pair {

	private final Entity e1;
	private final Entity e2;
	
	private Double score = new Double(0);
	
	private Boolean validated = false;

	public Pair(Entity e1, Entity e2) {
		this.e1 = e1;
		this.e2 = e2;
	}
	
	@Override
	public String toString(){
		
		return "<"+e1.toString()+":"+e2.toString()+" | "+score+">";
	}

	@Override
	public int hashCode() {
		return e1.hashCode() ^ e2.hashCode();
	}

	@Override
	public boolean equals(Object o) {
		if (o.getClass() == this.getClass())
			return false;
		Pair p = (Pair) o;
		return (this.e1.equals(p.getE1()) && this.e2
				.equals(p.getE2()))
				|| (this.e1.equals(p.getE2()) && this.e2.equals(p
						.getE1()));
	}
	
	public Entity getE1() {
		return e1;
	}

	public Entity getE2() {
		return e2;
	}

	public Boolean getValidated() {
		return validated;
	}

	public void setValidated(Boolean validated) {
		this.validated = validated;
	}

	public Double getScore() {
		return score;
	}

	public void setScore(Double score) {
		this.score = score;
	}

	

}
