package com.senolys.com3t.deduplication.indexing.pairrange;

import com.senolys.com3t.deduplication.model.Entity;

/**
 * An EntityKeyPair is used in the 2nd MR phase. It's composed of an Entity and it's EntityIndex.
 * @author Joffrey
 *
 */
public class EntityKeyPair {

	private Entity entity;

	private Integer entityIndex;

	public EntityKeyPair(Entity entity, Integer entityIndex) {
		super();
		this.entity = entity;
		this.entityIndex = entityIndex;
	}
	
	@Override
	public String toString(){
		String result = entity.getKey()+",";
		result += "ei:"+entityIndex;
		return result;
	}

	public Entity getEntity() {
		return entity;
	}

	public void setEntity(Entity entity) {
		this.entity = entity;
	}

	public Integer getEntityIndex() {
		return entityIndex;
	}

	public void setEntityIndex(Integer entityIndex) {
		this.entityIndex = entityIndex;
	}
}
