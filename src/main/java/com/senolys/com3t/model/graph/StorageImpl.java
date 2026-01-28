package com.senolys.com3t.model.graph;

import java.util.HashSet;
import java.util.LinkedList;
import java.util.Map;
import java.util.Set;

import org.apache.commons.lang3.tuple.Pair;

public class StorageImpl implements Storage{
	
	private String name;

	private StorageManager storage;

	public StorageImpl(StorageManager storage) {
		super();
		this.setStorage(storage);
	}

	public StorageImpl(String name, Boolean isNew, String[] nodes, String[] edges) {
		super();
		this.name = name;
		this.setStorage(new StorageManager(name));
	}

	@Override
	public String toString() {
		return storage.toString();
	}
	
	@Override
	public Boolean entity(String type, String id){
		return this.getStorage().createtNodeIfNotExist(type,id);
	}

	
	@Override
	public Boolean relationship(String typeParent, String idParent, String type, String id, String relation, Integer order){
		return this.getStorage().createEdgeIfNotExist(typeParent, idParent, type, id, relation, order);
	}
	
	@Override
	public Boolean replaceRelationship(String typeParent, String idParent, String type, String id, String oldRelation, String newRelation, Integer order){	
		this.getStorage().removeEdge(typeParent, idParent, type, id, oldRelation);
		return relationship(typeParent, idParent, type, id, newRelation, order);
	}
	
	@Override
	@SuppressWarnings({ "rawtypes", "unchecked" })
	public void properties(String type, String id, Pair... props){
		for(Pair<String,String> p : props){
			this.getStorage().addProperty(type,id, p.getKey(), p.getValue());
		}
	}
	
	public String getEntity(String identifier, String type){
		return this.getStorage().getNodeIdentifier(identifier, type);
	}

	public Map<String,String> getEntities(String type){
		return this.getStorage().getAllNodesFromClass(type);
	}
	
	public Set<String> getChilds(String type, String identifier, String relation){
		Set<String> childs = new HashSet<String>();		
		childs.addAll(this.getStorage().getChilds(type, identifier, relation));
		return childs;
	}
	
	public LinkedList<String> getOrderedChilds(String type, String identifier, String relation){
		LinkedList<String> childs = this.getStorage().getOrderedChilds(type, identifier, relation);
		return childs;
	}
	
	public Map<String,String> getProperties(String id, String type){
		return this.getStorage().getProperties(id, type);
	}
	
	/*public Set<String> getChilds(Vertex v, String relation){
		Set<String> childs = new HashSet<String>();
		for (Iterator<String> iterator = this.getStorage().getChilds(v, relation).iterator(); iterator.hasNext();) {
			String c = (String) iterator.next();
			childs.add(c);
		}
		return childs;
	}
	
	public List<Data> getChildDataFromEntity(String identifier, String type){
		return this.getStorage().getChildDataFromEntity(identifier, type);
	}

	@Override
	public Collection<Entity> search(String data, List<String> filters) {
		Set<Entity> entities = new HashSet<Entity>();
		String[] splitted = data.split("[\\W]");
		for (String str : splitted) {
			entities.addAll(storage.getAllRootNodesFromData(str,filters));
		}
		return entities;
	}
	
	public Collection<String> getAllRelationsFromEntity(String entity){
		return storage.getAllRelationsFromClass(entity,null);
	}
	
	public Collection<String> getAllEntityTypes(){
		return storage.getAllTypesFromClass(Vocabulary.ENTITY,true);
	}

	@Override
	public void importFromMigration(Collection<LinkedList<Action>> records) {
		mImport.process(records);
		
		storage.addNodeTypes(mImport.getClassEntities().values());
		storage.addRelationTypes(mImport.getPropertyEntities().values());
		storage.addNodes(mImport.getClassEntities().values());
		storage.addRelations(mImport.getPropertyEntities().values());
	}*/
	
	public StorageManager getStorage() {
		return storage;
	}

	public void setStorage(StorageManager storage) {
		this.storage = storage;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	
	
	
}
