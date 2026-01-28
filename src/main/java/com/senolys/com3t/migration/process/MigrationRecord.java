package com.senolys.com3t.migration.process;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.logging.Logger;

import com.senolys.com3t.input.format.MetaGroup;
import com.senolys.com3t.migration.model.out.MigrationAttribute;
import com.senolys.com3t.migration.model.out.MigrationEntity;
import com.senolys.com3t.migration.model.out.MigrationRelationship;
import com.senolys.com3t.migration.model.out.ModelObject;


public class MigrationRecord {
	
	private static final Logger logger = Logger.getLogger(MigrationRecord.class.getName());

    // private Map<Metadata, List<String>> data;
    private List<MetaGroup> data;

    private List<ModelObject> objects;

    private Map<String, MigrationEntity> result;

    private String identifier = "";

    // public MigrationRecord(Map<Metadata, List<String>> data) {
    public MigrationRecord(final List<MetaGroup> data) {
        super();
        this.data = data;
        this.objects = new ArrayList<>();
        this.result = new HashMap<>();
        initializeIdentifier();
    }

    public void initializeIdentifier() {

        // The first part of the identifier is generated from record data
        for (final MetaGroup mG : data) {
            // System.out.println("Initialize identifier "+mG);
            for (final LinkedList<String> ls : mG.getData().values()) {
                for (final String string : ls) {
					String ts = "";
                    if (string != null) {
                        if (string.length() > 2) {
                            ts = string.substring(0, 2);

                        } else if (string.length() > 0) {
                            ts = string.substring(0, string.length() - 1);
                        }
                        this.setIdentifier(this.getIdentifier() + ts);
                        if (this.getIdentifier().length() > 50) {
                            break;
                        }
                    }
                }
                if (this.getIdentifier().length() > 50) {
                    break;
                }
            }
            if (this.getIdentifier().length() > 50) {
                break;
            }
        }

        // the last part of the identifier uses an identifier generator
        this.setIdentifier(clean((this.getIdentifier() + UUID.randomUUID()).replaceAll("[^A-Za-z]+", "").replaceAll("([\\r\\n\\t])", "")));
    }

    /**
     * Method that transform the extracted objects to a network of entities
     * (result)
     */
    public void normalize() {

        // put first the entities by reference in the map
        for (final ModelObject modelObject : objects) {
            final ModelObject obj = modelObject;

            if (obj instanceof MigrationEntity me) {
                // entity already added, we only keep one instance by reference
                if (!result.containsKey(me.getReference())) {
                    result.put(me.getReference(), me);
                }
            }
        }

        // assign then the attributes and relationships
        for (final ModelObject modelObject : objects) {
            final ModelObject obj = modelObject;

            // Apply an attribute to an entity
            if (obj instanceof MigrationAttribute)
            {
            	
                // the attribute view is in the same MetaGroup of the entity
                // view, the link is direct
                if (result.containsKey(obj.getReference())) {
                    final MigrationEntity me = result.get(obj.getReference());
                    me.getAttributes().add((MigrationAttribute) obj);
                    if (obj.getIsDomainIdentifier()) {
                    	// add the pattern data here
                    	if(obj.getDomainIdentifier() != null && !obj.getDomainIdentifier().isBlank()) {
                    		// if the domainIdentifier in mapping precise a specific URI pattern
                    		me.setDomainIdentifier(obj.getDomainIdentifier()+obj.getData().replaceAll("\\s+",""));
                    	}else {
                    		me.setDomainIdentifier(obj.getData());
                    	}
                        
                    }
                } else {
                    // TODO experimental
                    // the attribute view is not in the same MetaGroup as entity
                    // view. Let's use a more general reference stored
                    // exceptionally in the target attribute to locate the
                    // relevant entity.
                    for (final MigrationEntity migrationEntity : result.values()) {
                        final MigrationEntity me = migrationEntity;

                        if (me.getReference().startsWith(obj.getTarget())) {
                            me.getAttributes().add((MigrationAttribute) obj);

                            if (obj.getIsDomainIdentifier()) {
                            	// TODO, add the pattern data here
                            	if(obj.getDomainIdentifier() != null && !obj.getDomainIdentifier().isBlank()) {
                            		// if the domainIdentifier in mapping precise a specific URI pattern
                            		// TODO beta test 11/10/2024
                            		me.setDomainIdentifier(obj.getDomainIdentifier()+obj.getData().replaceAll("\\s+",""));
                            	}else {
                            		me.setDomainIdentifier(obj.getData());
                            	}
                                
                            }
                        }
                    }
                }

                /*
                 * if (!found) {
                 * System.out.println("Attribute " + obj.getIdentifier()
                 * + " with unknown target: " + obj.getReference());
                 * }
                 */

                // Apply a relationship in the record objects
            }
            else if (obj instanceof MigrationRelationship)
            {
                if (result.containsKey(obj.getTarget())) {
                    obj.setDestIdentifier(result.get(obj.getTarget()).getIdentifier());
                    // now check the source (domain)
                    if (result.containsKey(obj.getReference())) {
                        result.get(obj.getReference()).getRelationships().add((MigrationRelationship) obj);

                        // System.out.println("Add relationship from "+obj.getIdentifier()+" to: "+result.get(obj.getTarget()).getIdentifier()+" for
                        // reference: "+obj.getReference());

                    } else {
                        // System.out.println("Relationship "+obj.getIdentifier()+" with unknown source "+obj.getReference()+" !");
                    }
                } else {

                    Boolean found = false;

                    // TODO, Experimental !!
                    // Special code to deal with relationships not found at level 1 or 2.
                    // level > 2 relationships can occur when a multiple equal metadata appear in a same metagroup and this metadata is concerned by a
                    // relationship (mapping).
                    // This sample of code gives an extension to level2 relationships feature but should be deeply tested...
                    for (final MigrationEntity migrationEntity : result.values()) {
                        final MigrationEntity me = migrationEntity;

                        if (result.containsKey(obj.getReference()) && me.getReference().startsWith(obj.getTarget())) {

                            // In case of multiple metadata in same metagroup, the corresponding relationships should be duplicated
                            // Thus, we must create new instances of MigrationRelation to prevent bad pointer referencing.
                            final MigrationRelationship mrn = MigrationRelationship.newInstance((MigrationRelationship) obj);
                            mrn.setDestIdentifier(me.getIdentifier());

                            // System.out.println("Relationship "+obj.getIdentifier()+", ref: "+obj.getReference()+", target: "+ obj.getTarget() + ",
                            // dest: "+me.getIdentifier());
                            result.get(obj.getReference()).getRelationships().add(mrn);
                            found = true;
                        }
                    }

                    if (!found) {
                        // System.out.println("Relationship "+obj.getIdentifier()+" with unknown target: "+ obj.getTarget() + " !");
                    }
                }
            }
        }

        this.objects.clear();
    }

    public String clean(final String dirty) {
        if (dirty != null) {
            final char[] charfield = dirty.toCharArray();
            String clean = "";
            for (final char element : charfield) {
                if (Character.isLetter(element)) {
                    clean += element;
                } else if (Character.isDigit(element)) {
                    clean += element;
                }
            }
            return clean;
        } else {
            return null;
        }
    }

    public List<ModelObject> getObjects() {
        return objects;
    }

    public void setObjects(final List<ModelObject> objects) {
        this.objects = objects;
    }

    /**
     * Add an object to the migration record. Checks and use alternateUri if exists
     * @param obj
     */
    public void addObject(ModelObject obj){ 
        if (obj != null) {
			//use alternate URI if available
			if (obj.getAlternateUri() != null && !obj.getAlternateUri().isEmpty()) {
				obj.setUri(obj.getAlternateUri());
			}
			this.objects.add(obj);
		}
    }

    public List<MetaGroup> getData() {
        return data;
    }

    public void setData(final List<MetaGroup> data) {
        this.data = data;
    }

    public Map<String, MigrationEntity> getResult() {
        return result;
    }

    public void setResult(final Map<String, MigrationEntity> result) {
        this.result = result;
    }

    public String getIdentifier() {
        return identifier;
    }

    public void setIdentifier(final String identifier) {
        this.identifier = identifier;
    }

}
