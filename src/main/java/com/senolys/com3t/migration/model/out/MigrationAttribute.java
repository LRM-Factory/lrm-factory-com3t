package com.senolys.com3t.migration.model.out;

import com.fasterxml.jackson.annotation.JsonIgnore;

import java.util.ArrayList;
import java.util.List;

public class MigrationAttribute extends ModelObject{
	
	public MigrationAttribute() {
		super();
		this.setTarget("");
	}

	private MigrationAttribute(MigrationAttribute other){
		super(other);
	}
	
	public static MigrationAttribute newInstance(MigrationAttribute another){
		return new MigrationAttribute(another);
	}
	
	@Override
	public String toString() {
		return "Attribute: "+this.getType();
	}

}
