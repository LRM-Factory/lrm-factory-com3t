package com.senolys.com3t.model.graph;

import java.util.LinkedList;
import java.util.Map;
import java.util.Set;

import org.apache.commons.lang3.tuple.Pair;

public interface Storage {
	
	Boolean entity(String type, String id);
	
	Boolean relationship(String typeParent, String idParent, String type, String id, String relation, Integer order);

	void properties(String type, String id, @SuppressWarnings("rawtypes") Pair... props);
	
	String getEntity(String identifier, String type);

	Map<String,String> getEntities(String type);
	
	Set<String> getChilds(String type, String identifier, String relation);
	
	LinkedList<String> getOrderedChilds(String type, String identifier, String relation);
	
	Map<String,String> getProperties(String id, String type);
	
	Boolean replaceRelationship(String typeParent, String idParent, String type, String id, String oldRelation, String newRelation, Integer order);
	
	@Override
	String toString();
	//public List<Data> getChildDataFromEntity(String identifier, String type);


}
