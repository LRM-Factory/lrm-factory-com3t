package com.senolys.com3t.migration.model.out;

public class MigrationRelationship extends ModelObject{

	public MigrationRelationship() {
		super();
	}

	private MigrationRelationship(MigrationRelationship other) {
		super(other);
	}

	public static MigrationRelationship newInstance(MigrationRelationship other) {
		return new MigrationRelationship(other);
    }

	
	@Override
	public String toString() {
		return "Relationship: "+this.getType();
	}
}
