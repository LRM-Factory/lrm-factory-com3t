package com.senolys.com3t.model.dto;

import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.senolys.com3t.migration.model.out.MigrationAttribute;
import com.senolys.com3t.migration.model.out.MigrationEntity;
import com.senolys.com3t.migration.model.out.MigrationRelationship;
import com.senolys.com3t.migration.model.out.ModelObject;
import com.senolys.com3t.migration.model.out.OntologyRepository;
import com.senolys.com3t.migration.model.out.OntologyVocabulary;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonPropertyOrder({"constants", "entities", "attributes", "relationships"})
public class Outcoming {

	public String FRBRER = "http://iflastandards.info/ns/fr/frbr/frbrer";
	public String FRSAD = "http://iflastandards.info/ns/fr/frsad";
	public String RDA = "http://rdaregistry.info/Elements";
	public String DBPEDIA = "http://dbpedia.org/ontology";
	public String FOAF = "http://xmlns.com/foaf/0.1";
	public String RDVOCAB = "http://rdvocab.info/ElementsGr3";
	public String SKOS = "http://www.w3.org/2004/02/skos/core";
	public String COM3T = "http://senolys.com/com3t";

	// RDA categories
	public String catClass = "c";
	public String catAgent = "a";
	public String catWork = "w";
	public String catPlace = "p";
	public String catExpression = "e";
	public String catManifestation = "m";
	public String catNomen = "n";
	public String catItem = "i";
	public String catUnconstraingned = "u";
	public String catObject = "o";
	public String catRDA = "x";


	private HashMap<String, MigrationEntity> entities;
	private HashMap<String, MigrationAttribute> attributes;
	private HashMap<String, MigrationRelationship> relationships;

	public Outcoming(
			HashMap<String, MigrationEntity> entities,
			HashMap<String, MigrationAttribute> attributes,
			HashMap<String, MigrationRelationship> relationships) {
		this.entities = entities;
		this.attributes = attributes;
		this.relationships = relationships;
	}

	public ModelObject getObjectFromName(String name) {
		if (name != null && !name.isEmpty()) {
			ModelObject result = entity(name);
			if (result == null) {
				result = attribute(name);
				if (result == null) {
					result = relationship(name);
				}
			}
			return result;
		} else {
			return null;
		}
	}

	public MigrationEntity entity(String name) {
		MigrationEntity entity = entities.get(name);
		if (entity != null) {
			return MigrationEntity.newInstance(entity);
		} else {
			return null;
		}
	}

	public MigrationAttribute attribute(String name) {
		MigrationAttribute attribute = attributes.get(name);
		if (attribute != null) {
			return MigrationAttribute.newInstance(attribute);
		} else {
			return null;
		}
	}

	public MigrationRelationship relationship(String name) {
		MigrationRelationship relationship = relationships.get(name);
		if (relationship != null) {
			return MigrationRelationship.newInstance(relationship);
		} else {
			return null;
		}
	}

	/**
	 * Finds a MigrationRelationship that has the specific alias
	 * @param alias an alias for the relationship
	 * @return the relationship or, if not found, null
	 */
	public MigrationRelationship relationshipByAlias(String alias) {
		for (MigrationRelationship relationship : relationships.values()) {
			if (relationship.getAlias() != null && relationship.getAlias().contains(alias)) {
				return MigrationRelationship.newInstance(relationship);
			}
		}
		return null;
	}

	/**
	 * Finds a MigrationRelationship that has the specific alias, and with matching sourceType and targetType
	 * @param alias an alias for the relationship
 	 * @param sourceType the type of source entity of the relationship
	 * @param targetType the type of target entity of the relationship
	 * @return the relationship or, if not found, null
	 */
	public MigrationRelationship relationshipByAlias(String alias, String sourceType, String targetType) {

		for (MigrationRelationship relationship : relationships.values()) {
			if (relationship.getAlias() != null
					&& relationship.getAlias().contains(alias)
					&& relationship.getSourceType().equals(sourceType)
					&& relationship.getTargetType().equals(targetType)
			) {
				return MigrationRelationship.newInstance(relationship);
			}
		}
		return null;
	}

	public LinkedList<String> getEntitiesClasses() {
		return new LinkedList<>(entities.keySet());
	}

	public static Outcoming getDefault() {
		List<OntologyVocabulary> entities = List.of(
				OntologyVocabulary.WORK,
				OntologyVocabulary.EXPRESSION,
				OntologyVocabulary.MANIFESTATION,
				OntologyVocabulary.PUBLICATION,
				OntologyVocabulary.ITEM,
				OntologyVocabulary.AGENT,
				OntologyVocabulary.PERSON,
				OntologyVocabulary.CORPORATEBODY,
				OntologyVocabulary.PLACE,
				OntologyVocabulary.THEMA,
				OntologyVocabulary.NOMEN
		);

		List<OntologyVocabulary> attributes = List.of(
				// WORK
				OntologyVocabulary.titleOfTheWork,
				OntologyVocabulary.variantTitleForTheWork,
				OntologyVocabulary.identifierForTheWork,
				OntologyVocabulary.preferredTitleForTheWork,
				OntologyVocabulary.otherDistinguishingCharacteristicOfTheWork,
				OntologyVocabulary.systemOfOrganization,
				OntologyVocabulary.dateOfWork,
				OntologyVocabulary.numberingOfPart,
				// EXPRESSION
				OntologyVocabulary.identifierForTheExpression,
				OntologyVocabulary.languageOfExpression,
				OntologyVocabulary.contentType,
				OntologyVocabulary.summarizationOfTheContent,
				OntologyVocabulary.otherDistinguishingCharacteristicOfTheExpression,
				OntologyVocabulary.noteOnExpression,
				// MANIFESTATION
				OntologyVocabulary.identifierForTheManifestation,
				OntologyVocabulary.title,
				OntologyVocabulary.abbreviatedTitle,
				OntologyVocabulary.parallelTitleProper,
				OntologyVocabulary.keyTitle,
				OntologyVocabulary.variantTitle,
				OntologyVocabulary.otherTitleInformation,
				OntologyVocabulary.dateOfPublication,
				OntologyVocabulary.dateOfManufacture,
				OntologyVocabulary.extent,
				OntologyVocabulary.frequency,
				OntologyVocabulary.noteOnFrequency,
				OntologyVocabulary.noteOnNumberingOfSerials,
				OntologyVocabulary.noteOnExtentOfManifestation,
				OntologyVocabulary.dimensions,
				OntologyVocabulary.statementOfResponsibilityRelatingToTitleProper,
				OntologyVocabulary.manufacturersName,
				OntologyVocabulary.carrierType,
				OntologyVocabulary.noteOnCarrier,
				OntologyVocabulary.noteOnManifestation,
				OntologyVocabulary.editionStatement,
				OntologyVocabulary.numberingWithinSeries,
				OntologyVocabulary.termsOfAvailability,
				OntologyVocabulary.issnOfSeries,
				OntologyVocabulary.restrictionOnAccessToManifestation,
				OntologyVocabulary.noteOnSeriesStatement,
				OntologyVocabulary.noteOnPublicationStatement,
				OntologyVocabulary.noteOnTitle,
				OntologyVocabulary.noteOnStatementOfResponsibility,
				OntologyVocabulary.noteOnEditionStatement,
				OntologyVocabulary.otherTitleInformationOfSeries,
				OntologyVocabulary.detailsOfDigitalFileCharacteristic,
				OntologyVocabulary.duration,
				OntologyVocabulary.videoFormat,
				// ITEM
				OntologyVocabulary.identifierForTheItem,
				OntologyVocabulary.depositor,
				OntologyVocabulary.hasFingerprint,
				OntologyVocabulary.noteOnItem,
				OntologyVocabulary.restrictionOnAccessToItem,
				OntologyVocabulary.owner,
				// AGENT
				OntologyVocabulary.nameOfTheAgent,
				OntologyVocabulary.nameOfAgent,
				OntologyVocabulary.firstname,
				OntologyVocabulary.lastname,
				OntologyVocabulary.identifierForTheAgent,
				OntologyVocabulary.dateAssociatedWithTheAgent,
				OntologyVocabulary.otherDesignationAssociatedWithTheAgent,
				// PERSON
				OntologyVocabulary.nameOfThePerson,
				OntologyVocabulary.firstname,
				OntologyVocabulary.lastname,
				OntologyVocabulary.identifierForThePerson,
				OntologyVocabulary.dateAssociatedWithThePerson,
				OntologyVocabulary.otherDesignationAssociatedWithThePerson,
				OntologyVocabulary.addressOfThePerson,
				// CORPORATE_BODY
				OntologyVocabulary.nameOfTheCorporateBody,
				OntologyVocabulary.variantNameForTheCorporateBody,
				OntologyVocabulary.identifierForTheCorporateBody,
				OntologyVocabulary.otherDesignationAssociatedWithTheCorporateBody,
				OntologyVocabulary.otherDesignation,
				OntologyVocabulary.periodOfActivityOfTheCorporateBody,
				OntologyVocabulary.addressOfTheCorporateBody,
				OntologyVocabulary.numberOfAConferenceEtc,
				// PLACE
				OntologyVocabulary.nameOfAPlace,
				OntologyVocabulary.preferredNameForAPlace,
				// THEMA
				OntologyVocabulary.hasTypeOfThema,
				// NOMEN
				OntologyVocabulary.hasTypeOfNomen,
				OntologyVocabulary.hasLanguageOfNomen,
				OntologyVocabulary.hasFormOfNomen,
				OntologyVocabulary.prefLabel,
				// OTHER
				OntologyVocabulary.country,
				// PROCESSING DATA [Should not appear in the FRBRization result]
				OntologyVocabulary.processingWorkDedupKey,
				OntologyVocabulary.processingExpressionDedupKey,
				OntologyVocabulary.blockingKeyPlace,
				OntologyVocabulary.blockingKeyWork,
				OntologyVocabulary.recordKey
		);

		List<OntologyVocabulary> relationships = List.of(
				OntologyVocabulary.creator,
				OntologyVocabulary.author,
				OntologyVocabulary.degreeSupervisor,
				OntologyVocabulary.librettist,
				OntologyVocabulary.lyricist,
				OntologyVocabulary.composer,
				OntologyVocabulary.director,
				OntologyVocabulary.inSeries,
				OntologyVocabulary.otherPFCWork,
				OntologyVocabulary.wholePartWorkRelationship,
				OntologyVocabulary.containedInWork,
				OntologyVocabulary.containerOfWork,
				OntologyVocabulary.relatedWork,
				OntologyVocabulary.expressionOfWork,
				OntologyVocabulary.subjectRelationship,
				OntologyVocabulary.seriesContainerOf,
				OntologyVocabulary.hostInstitution,
				OntologyVocabulary.continuationOfWork,
				OntologyVocabulary.continuedByWork,
				OntologyVocabulary.supplementToWork,
				OntologyVocabulary.supplementWork,
				OntologyVocabulary.complementedByWork,
				OntologyVocabulary.replacementInPartOfWork,
				OntologyVocabulary.replacedInPartByWork,
				OntologyVocabulary.replacementOfWork,
				OntologyVocabulary.augmentedByWork,
				OntologyVocabulary.adaptedAsMotionPictureWork,
				OntologyVocabulary.adaptedAsGraphicNovelWork,
				OntologyVocabulary.manifestationOfExpression,
				OntologyVocabulary.augmentedByExpression,
				OntologyVocabulary.translatedAs,
				OntologyVocabulary.translationOf,
				OntologyVocabulary.translator,
				OntologyVocabulary.editor,
				OntologyVocabulary.arrangerOfMusic,
				OntologyVocabulary.writerOfPreface,
				OntologyVocabulary.writerOfPostface,
				OntologyVocabulary.actor,
				OntologyVocabulary.performer,
				OntologyVocabulary.photographer,
				OntologyVocabulary.programmer,
				OntologyVocabulary.audioEngineer,
				OntologyVocabulary.editorOfMovingImageWork,
				OntologyVocabulary.conductor,
				OntologyVocabulary.cartographer,
				OntologyVocabulary.contributor,
				OntologyVocabulary.commentator,
				OntologyVocabulary.illustrator,
				OntologyVocabulary.narrator,
				OntologyVocabulary.publisher,
				OntologyVocabulary.publisherLevel2,
				OntologyVocabulary.placeOfPublication,
				OntologyVocabulary.placeOfPublicationLevel2,
				OntologyVocabulary.manifestationExemplified,
				OntologyVocabulary.manifestationExemplifiedLevel2,
				OntologyVocabulary.containerOfManifestation,
				OntologyVocabulary.containedInManifestation,
				OntologyVocabulary.alsoIssuedAs,
				OntologyVocabulary.workManifested,
				OntologyVocabulary.locationOfConferenceEtc,
				OntologyVocabulary.locationOfConferenceEtc2,
				OntologyVocabulary.hasAppellationLevel1,
				OntologyVocabulary.hasAppellationLevel2
		);

		HashMap<String, MigrationEntity> tmpEntities = new HashMap<>();
		for (OntologyVocabulary o : entities) {
			tmpEntities.put(o.name(), OntologyRepository.entity(o.name()));
		}

		HashMap<String, MigrationAttribute> tmpAttr = new HashMap<>();
		for (OntologyVocabulary o : attributes) {
			tmpAttr.put(o.name(), OntologyRepository.attribute(o.name()));
		}

		HashMap<String, MigrationRelationship> tmpRelation = new HashMap<>();
		for (OntologyVocabulary o : relationships) {
			tmpRelation.put(o.name(), OntologyRepository.relationship(o.name()));
		}
		return new Outcoming(tmpEntities, tmpAttr, tmpRelation);
	}


}
