package com.senolys.com3t.service;

import java.util.HashMap;
import java.util.Map;

import com.senolys.com3t.storage.elastic.ElasticEntity;

public class EntityTransformationDTO {

	private Map<String, ElasticEntity> createdEntities;

	private Map<String, String> uriEquivalences;

	public EntityTransformationDTO(){
		createdEntities = new HashMap<String, ElasticEntity>();
		uriEquivalences = new HashMap<String, String>();
	}

    public Map<String, ElasticEntity> getCreatedEntities() {
        return createdEntities;
    }

    public void setCreatedEntities(Map<String, ElasticEntity> createdEntities) {
        this.createdEntities = createdEntities;
    }

    public Map<String, String> getUriEquivalences() {
        return uriEquivalences;
    }

    public void setUriEquivalences(Map<String, String> uriEquivalences) {
        this.uriEquivalences = uriEquivalences;
    }
}
