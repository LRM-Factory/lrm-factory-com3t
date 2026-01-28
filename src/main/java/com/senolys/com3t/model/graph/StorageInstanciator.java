package com.senolys.com3t.model.graph;

public class StorageInstanciator {
	
	public static Storage createFirst(String name, String[] nodes, String[] edges){
		return new StorageImpl(name,true,nodes,edges);
	}
	
	public static Storage open(String name){
		return new StorageImpl(name,false,null,null);
	}

}
