package com.senolys.com3t.storage.elastic;

import com.senolys.com3t.migration.model.Project;
import com.senolys.com3t.migration.model.out.MigrationAttribute;
import com.senolys.com3t.migration.model.out.MigrationEntity;
import com.senolys.com3t.migration.model.out.OntologyVocabulary;
import com.senolys.com3t.model.dto.Outcoming;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.elasticsearch.annotations.*;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

@Document(indexName = "elasticentityindex", versionType = Document.VersionType.FORCE)
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ElasticEntity {

	@Id
	@Field(type = FieldType.Text)
	private String id;

	@MultiField(
			mainField = @Field(type= FieldType.Text, name = "identifier"),
			otherFields = @InnerField(suffix = "keyword", type = FieldType.Keyword)
	)
	private String identifier;

	@Field(type = FieldType.Text)
	private String type;

	@Field(type = FieldType.Text)
	private String uri;

	@Field(type = FieldType.Text, name = "recordid")
	private String recordId;

	@Field(type = FieldType.Text, name = "title")
	private String title;

	@Field(type = FieldType.Nested)
	private List<Property> attributes;

	@Field(type = FieldType.Nested)
	private List<Property> relationships;

	@Field(type = FieldType.Nested)
	private List<Property> projects;

	public ElasticEntity(String project, String identifier, String type) {
		super();
		int maxLength = Math.min(identifier.length(), 480);
		this.id = identifier.substring(0, maxLength) + new Random().nextLong();
		this.identifier = identifier;
		this.type = type;
		attributes = new ArrayList<Property>();
		relationships = new ArrayList<Property>();
		projects = new ArrayList<Property>();
		projects.add(new Property(Project.URI, project));
	}

	public String getPropertyValue(String uri) {
		for (Iterator<Property> iterator = attributes.iterator(); iterator.hasNext(); ) {
			Property p = iterator.next();
			if (p.getUri().equals(uri)) {
				return p.getValue();
			}
		}
		return null;
	}

	public void addAttribute(Property property) {
		attributes.add(property);
	}

	public void addProject(String projectIdentifier) {
		projects.add(new Property(Project.URI, projectIdentifier));
	}

	public void addRelationship(String uri, String to) {
		relationships.add(new Property(uri, to));
	}

	/**
	 * Copy all attributes of a MigrationEntity to this ElasticEntity
	 * If the MigrationEntity has a titleOfWork attribute, then the title of ElasticEntity is set to its value
	 *
	 * @param migrationEntity the migration entity
	 * @param outcoming       URLs vocabulary
	 */
	public void copyAttributesFrom(MigrationEntity migrationEntity, Outcoming outcoming) {
		for (MigrationAttribute attribute : migrationEntity.getAttributes()) {
			if (!attribute.getUri().startsWith(outcoming.COM3T) && attribute.getData() != null) {
				this.addAttribute(new Property(attribute.getUri(), attribute.getData()));
				if (attribute.getUri().equals(
						outcoming.attribute(OntologyVocabulary.titleOfTheWork.name()).getUri())) {
					this.setTitle(attribute.getData());
				}
			}
		}
	}
}
