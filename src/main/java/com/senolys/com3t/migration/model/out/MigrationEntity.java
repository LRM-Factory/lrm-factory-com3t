package com.senolys.com3t.migration.model.out;

import java.util.ArrayList;

public class MigrationEntity extends ModelObject {

	public MigrationEntity() {
		super.setAttributes(new ArrayList<MigrationAttribute>());
		super.setRelationships(new ArrayList<MigrationRelationship>());
	}

	private MigrationEntity(MigrationEntity another) {
		super(another);
	}

	public static MigrationEntity newInstance(MigrationEntity another){
		return new MigrationEntity(another);
	}

	@Override
	public String toString() {
		// return "Entity: "+this.getType();
		return this.getIdentifier();
	}
}
