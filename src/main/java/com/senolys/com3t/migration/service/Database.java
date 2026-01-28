package com.senolys.com3t.migration.service;

import com.senolys.com3t.io.Message;
import com.senolys.com3t.io.MessageType;
import com.senolys.com3t.model.graph.Storage;
import com.senolys.com3t.model.graph.StorageInstanciator;

public class Database {
	
	private String name;

	private Storage storage;

	public Database() {
		super();
	}

	public Message openDatabase() {
		Message m = null;
		Storage s = StorageInstanciator.open(this.name);
		if(s == null){
			m = new Message("Database Initialisation","Error while opening the database "+name,MessageType.ERROR);
		}else{
			this.setStorage(s);
			m = new Message("Database Initialisation","Database "+name+" has been successfully openned",MessageType.SUCCESS);
		}
		return m;
	}
	
	/**
	 * Warning ! This method should only be called by an administrator because
	 * creating a database on an existing one can give unexpected results.
	 * 
	 * @param name
	 * @param nodes
	 */
	public Message createDatabase(String[] nodes, String[] edges) {
		Message m = null;
		Storage s = StorageInstanciator.createFirst(name, nodes,edges);
		if(s == null){
			m = new Message("Database Initialisation","Error while creating database "+name,MessageType.ERROR);
		}else{
			this.setStorage(s);
			m = new Message("Database Initialisation","Database "+name+" has been successfully created",MessageType.SUCCESS);
		}
		return m;
	}

	public Storage getStorage() {
		return storage;
	}

	public void setStorage(Storage storage) {
		this.storage = storage;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

}
