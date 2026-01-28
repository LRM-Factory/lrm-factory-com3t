package com.senolys.com3t.migration.model.out;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

@SuppressWarnings("unused")
public class OntologyRepository {
	
	public final static String FRBRER = "http://iflastandards.info/ns/fr/frbr/frbrer";
	public final static String FRSAD = "http://iflastandards.info/ns/fr/frsad";
	public final static String RDA = "http://rdaregistry.info/Elements";
	public final static String DBPEDIA = "http://dbpedia.org/ontology";
	public final static String FOAF = "http://xmlns.com/foaf/0.1";
	public final static String RDVOCAB = "http://rdvocab.info/ElementsGr3";
	public final static String SKOS = "http://www.w3.org/2004/02/skos/core";
	public final static String COM3T = "http://senolys.com/com3t";
	
	// RDA categories
	public final static String catClass = "c";
	public final static String catAgent = "a";
	public final static String catWork = "w";
	public final static String catPlace = "p";
	public final static String catExpression = "e";
	public final static String catManifestation = "m";
	public final static String catItem = "i";
	public final static String catUnconstraingned = "u";
	
	public static ModelObject getObjectFromName(String vocabulary){
		if(vocabulary != null && !vocabulary.equals("")){
			ModelObject result = entity(vocabulary);
			if(result == null){
				result = attribute(vocabulary);
				if(result == null){
					result = relationship(vocabulary);
				}
			}
			return result;
		}else{
			return null;
		}
	}
	
	public static MigrationEntity entity(String vocabulary){
		if(vocabulary.equals(OntologyVocabulary.WORK.name())){
			return work();
		}
		else if(vocabulary.equals(OntologyVocabulary.EXPRESSION.name())){
			return expression();
		}
		else if(vocabulary.equals(OntologyVocabulary.MANIFESTATION.name())){
			return manifestation();
		}
		else if(vocabulary.equals(OntologyVocabulary.PUBLICATION.name())){
			return publication();
		}
		else if(vocabulary.equals(OntologyVocabulary.ITEM.name())){
			return item();
		}
		else if(vocabulary.equals(OntologyVocabulary.AGENT.name())){
			return agent();
		}
		else if(vocabulary.equals(OntologyVocabulary.PERSON.name())){
				return person();
		}
		else if(vocabulary.equals(OntologyVocabulary.CORPORATEBODY.name())){
			return corporatebody();
		}
		else if(vocabulary.equals(OntologyVocabulary.PLACE.name())){
			return place();
		}
		else if(vocabulary.equals(OntologyVocabulary.THEMA.name())){
			return thema();
		}
		else if(vocabulary.equals(OntologyVocabulary.NOMEN.name())){
			return nomen();
		}
		else{
			return null;
		}
	}
	
	public static MigrationAttribute attribute(String vocabulary){
		// WORK
		if(vocabulary.equals(OntologyVocabulary.titleOfTheWork.name())){
			return titleOfTheWork();
		}
		else if(vocabulary.equals(OntologyVocabulary.variantTitleForTheWork.name())){
			return variantTitleForTheWork();
		}
		else if(vocabulary.equals(OntologyVocabulary.identifierForTheWork.name())){
			return identifierForTheWork();
		}
		else if(vocabulary.equals(OntologyVocabulary.preferredTitleForTheWork.name())){
			return preferredTitleForTheWork();
		}
		else if(vocabulary.equals(OntologyVocabulary.otherDistinguishingCharacteristicOfTheWork.name())){
			return otherDistinguishingCharacteristicOfTheWork();
		}
		else if(vocabulary.equals(OntologyVocabulary.systemOfOrganization.name())){
			return systemOfOrganization();
		}
		else if(vocabulary.equals(OntologyVocabulary.dateOfWork.name())){
			return dateOfWork();
		}
		else if(vocabulary.equals(OntologyVocabulary.numberingOfPart.name())){
			return numberingOfPart();
		}
		// EXPRESSION
		else if(vocabulary.equals(OntologyVocabulary.identifierForTheExpression.name())){
			return identifierForTheExpression();
		}
		else if(vocabulary.equals(OntologyVocabulary.languageOfExpression.name())){
			return languageOfExpression();
		}
		else if(vocabulary.equals(OntologyVocabulary.contentType.name())){
			return contentType();
		}
		else if(vocabulary.equals(OntologyVocabulary.summarizationOfTheContent.name())){
			return summarizationOfTheContent();
		}
		else if(vocabulary.equals(OntologyVocabulary.otherDistinguishingCharacteristicOfTheExpression.name())){
			return otherDistinguishingCharacteristicOfTheExpression();
		}
		else if(vocabulary.equals(OntologyVocabulary.noteOnExpression.name())){
			return noteOnExpression();
		}
		// MANIFESTATION
		else if(vocabulary.equals(OntologyVocabulary.identifierForTheManifestation.name())){
			return identifierForTheManifestation();
		}
		else if(vocabulary.equals(OntologyVocabulary.title.name())){
			return title();
		}
		else if(vocabulary.equals(OntologyVocabulary.abbreviatedTitle.name())){
			return abbreviatedTitle();
		}
		else if(vocabulary.equals(OntologyVocabulary.parallelTitleProper.name())){
			return parallelTitleProper();
		}
		else if(vocabulary.equals(OntologyVocabulary.keyTitle.name())){
			return keyTitle();
		}
		else if(vocabulary.equals(OntologyVocabulary.variantTitle.name())){
			return variantTitle();
		}
		else if(vocabulary.equals(OntologyVocabulary.otherTitleInformation.name())){
			return otherTitleInformation();
		}
		else if(vocabulary.equals(OntologyVocabulary.dateOfPublication.name())){
			return dateOfPublication();
		}
		else if(vocabulary.equals(OntologyVocabulary.dateOfManufacture.name())){
			return dateOfManufacture();
		}
		else if(vocabulary.equals(OntologyVocabulary.extent.name())){
			return extent();
		}
		else if(vocabulary.equals(OntologyVocabulary.frequency.name())){
			return frequency();
		}
		else if(vocabulary.equals(OntologyVocabulary.noteOnFrequency.name())){
			return noteOnFrequency();
		}
		else if(vocabulary.equals(OntologyVocabulary.noteOnNumberingOfSerials.name())){
			return noteOnNumberingOfSerials();
		}
		else if(vocabulary.equals(OntologyVocabulary.noteOnExtentOfManifestation.name())){
			return noteOnExtentOfManifestation();
		}
		else if(vocabulary.equals(OntologyVocabulary.dimensions.name())){
			return dimensions();
		}
		else if(vocabulary.equals(OntologyVocabulary.statementOfResponsibilityRelatingToTitleProper.name())){
			return statementOfResponsibilityRelatingToTitleProper();
		}
		else if(vocabulary.equals(OntologyVocabulary.manufacturersName.name())){
			return manufacturersName();
		}
		else if(vocabulary.equals(OntologyVocabulary.carrierType.name())){
			return carrierType();
		}
		else if(vocabulary.equals(OntologyVocabulary.noteOnCarrier.name())){
			return noteOnCarrier();
		}
		else if(vocabulary.equals(OntologyVocabulary.noteOnManifestation.name())){
			return noteOnManifestation();
		}
		else if(vocabulary.equals(OntologyVocabulary.editionStatement.name())){
			return editionStatement();
		}
		else if(vocabulary.equals(OntologyVocabulary.numberingWithinSeries.name())){
			return numberingWithinSeries();
		}
		else if(vocabulary.equals(OntologyVocabulary.termsOfAvailability.name())){
			return termsOfAvailability();
		}
		else if(vocabulary.equals(OntologyVocabulary.issnOfSeries.name())){
			return issnOfSeries();
		}
		else if(vocabulary.equals(OntologyVocabulary.restrictionOnAccessToManifestation.name())){
			return restrictionOnAccessToManifestation();
		}
		else if(vocabulary.equals(OntologyVocabulary.noteOnSeriesStatement.name())){
			return noteOnSeriesStatement();
		}
		else if(vocabulary.equals(OntologyVocabulary.noteOnPublicationStatement.name())){
			return noteOnPublicationStatement();
		}
		else if(vocabulary.equals(OntologyVocabulary.noteOnTitle.name())){
			return noteOnTitle();
		}
		else if(vocabulary.equals(OntologyVocabulary.noteOnStatementOfResponsibility.name())){
			return noteOnStatementOfResponsibility();
		}
		else if(vocabulary.equals(OntologyVocabulary.noteOnEditionStatement.name())){
			return noteOnEditionStatement();
		}
		else if(vocabulary.equals(OntologyVocabulary.otherTitleInformationOfSeries.name())){
			return otherTitleInformationOfSeries();
		}
		else if(vocabulary.equals(OntologyVocabulary.detailsOfDigitalFileCharacteristic.name())){
			return detailsOfDigitalFileCharacteristic();
		}
		else if(vocabulary.equals(OntologyVocabulary.duration.name())){
			return duration();
		}
		else if(vocabulary.equals(OntologyVocabulary.videoFormat.name())){
			return videoFormat();
		}
		// ITEM
		else if(vocabulary.equals(OntologyVocabulary.identifierForTheItem.name())){
			return identifierForTheItem();
		}
		else if(vocabulary.equals(OntologyVocabulary.depositor.name())){
			return depositor();
		}
		else if(vocabulary.equals(OntologyVocabulary.hasFingerprint.name())){
			return hasFingerprint();
		}
		else if(vocabulary.equals(OntologyVocabulary.noteOnItem.name())){
			return noteOnItem();
		}
		else if(vocabulary.equals(OntologyVocabulary.restrictionOnAccessToItem.name())){
			return restrictionOnAccessToItem();
		}
		else if(vocabulary.equals(OntologyVocabulary.owner.name())){
			return owner();
		}
		// AGENT
		else if(vocabulary.equals(OntologyVocabulary.nameOfTheAgent.name())){
			return nameOfTheAgent();
		}
		else if(vocabulary.equals(OntologyVocabulary.nameOfAgent.name())){
			return nameOfAgent();
		}
		else if(vocabulary.equals(OntologyVocabulary.firstname.name())){
			return firstname();
		}
		else if(vocabulary.equals(OntologyVocabulary.lastname.name())){
			return lastname();
		}
		else if(vocabulary.equals(OntologyVocabulary.identifierForTheAgent.name())){
			return identifierForTheAgent();
		}
		else if(vocabulary.equals(OntologyVocabulary.dateAssociatedWithTheAgent.name())){
			return dateAssociatedWithTheAgent();
		}
		else if(vocabulary.equals(OntologyVocabulary.otherDesignationAssociatedWithTheAgent.name())){
			return otherDesignationAssociatedWithTheAgent();
		}
		// PERSON
		else if(vocabulary.equals(OntologyVocabulary.nameOfThePerson.name())){
			return nameOfThePerson();
		}
		else if(vocabulary.equals(OntologyVocabulary.firstname.name())){
			return firstname();
		}
		else if(vocabulary.equals(OntologyVocabulary.lastname.name())){
			return lastname();
		}
		else if(vocabulary.equals(OntologyVocabulary.identifierForThePerson.name())){
			return identifierForThePerson();
		}
		else if(vocabulary.equals(OntologyVocabulary.dateAssociatedWithThePerson.name())){
			return dateAssociatedWithThePerson();
		}
		else if(vocabulary.equals(OntologyVocabulary.otherDesignationAssociatedWithThePerson.name())){
			return otherDesignationAssociatedWithThePerson();
		}
		else if(vocabulary.equals(OntologyVocabulary.addressOfThePerson.name())){
			return addressOfThePerson();
		}
		// CORPORATE_BODY
		else if(vocabulary.equals(OntologyVocabulary.nameOfTheCorporateBody.name())){
			return nameOfTheCorporateBody();
		}
		else if(vocabulary.equals(OntologyVocabulary.variantNameForTheCorporateBody.name())){
			return variantNameForTheCorporateBody();
		}
		else if(vocabulary.equals(OntologyVocabulary.identifierForTheCorporateBody.name())){
			return identifierForTheCorporateBody();
		}
		else if(vocabulary.equals(OntologyVocabulary.otherDesignationAssociatedWithTheCorporateBody.name())){
			return otherDesignationAssociatedWithTheCorporateBody();
		}
		else if(vocabulary.equals(OntologyVocabulary.otherDesignation.name())){
			return otherDesignation();
		}
		else if(vocabulary.equals(OntologyVocabulary.periodOfActivityOfTheCorporateBody.name())){
			return periodOfActivityOfTheCorporateBody();
		}
		else if(vocabulary.equals(OntologyVocabulary.addressOfTheCorporateBody.name())){
			return addressOfTheCorporateBody();
		}
		else if(vocabulary.equals(OntologyVocabulary.numberOfAConferenceEtc.name())){
			return numberOfAConferenceEtc();
		}
		// PLACE
		else if(vocabulary.equals(OntologyVocabulary.nameOfAPlace.name())){
			return nameOfAPlace();
		}
		else if(vocabulary.equals(OntologyVocabulary.preferredNameForAPlace.name())){
			return preferredNameForAPlace();
		}
		// THEMA
		else if(vocabulary.equals(OntologyVocabulary.hasTypeOfThema.name())){
			return hasTypeOfThema();
		}
		// NOMEN
		else if(vocabulary.equals(OntologyVocabulary.hasTypeOfNomen.name())){
			return hasTypeOfNomen();
		}
		else if(vocabulary.equals(OntologyVocabulary.hasLanguageOfNomen.name())){
			return hasLanguageOfNomen();
		}
		else if(vocabulary.equals(OntologyVocabulary.hasFormOfNomen.name())){
			return hasFormOfNomen();
		}
		else if(vocabulary.equals(OntologyVocabulary.prefLabel.name())){
			return prefLabel();
		}
		// OTHER
		else if(vocabulary.equals(OntologyVocabulary.country.name())){
			return country();
		}
		// PROCESSING DATA [Should not appear in the FRBRization result]
		else if(vocabulary.equals(OntologyVocabulary.processingWorkDedupKey.name())){
			return processingWorkDedupKey();
		}
		else if(vocabulary.equals(OntologyVocabulary.processingExpressionDedupKey.name())){
			return processingExpressionDedupKey();
		}
		else if(vocabulary.equals(OntologyVocabulary.blockingKeyPlace.name())){
			return blockingKeyPlace();
		}
		else if(vocabulary.equals(OntologyVocabulary.blockingKeyWork.name())){
			return blockingKeyWork();
		}
		else if(vocabulary.equals(OntologyVocabulary.recordKey.name())){
			return recordKey();
		}
		else{
			return null;
		}
	}

	public static MigrationRelationship relationship(String vocabulary){
		// WORK
		if(vocabulary.equals(OntologyVocabulary.creator.name())){
			return creator();
		}
		else if(vocabulary.equals(OntologyVocabulary.author.name())){
			return author();
		}
		else if(vocabulary.equals(OntologyVocabulary.degreeSupervisor.name())){
			return degreeSupervisor();
		}
		else if(vocabulary.equals(OntologyVocabulary.librettist.name())){
			return librettist();
		}
		else if(vocabulary.equals(OntologyVocabulary.lyricist.name())){
			return lyricist();
		}
		else if(vocabulary.equals(OntologyVocabulary.composer.name())){
			return composer();
		}
		else if(vocabulary.equals(OntologyVocabulary.director.name())){
			return director();
		}
		else if(vocabulary.equals(OntologyVocabulary.inSeries.name())){
			return inSeries();
		}
		else if(vocabulary.equals(OntologyVocabulary.otherPFCWork.name())){
			return otherPFCWork();
		}
		else if(vocabulary.equals(OntologyVocabulary.wholePartWorkRelationship.name())){
			return wholePartWorkRelationship();
		}
		else if(vocabulary.equals(OntologyVocabulary.containedInWork.name())){
			return containedInWork();
		}
		else if(vocabulary.equals(OntologyVocabulary.containerOfWork.name())){
			return containerOfWork();
		}
		else if(vocabulary.equals(OntologyVocabulary.relatedWork.name())){
			return relatedWork();
		}
		else if(vocabulary.equals(OntologyVocabulary.expressionOfWork.name())){
			return expressionOfWork();
		}
		else if(vocabulary.equals(OntologyVocabulary.subjectRelationship.name())){
			return subjectRelationship();
		}
		else if(vocabulary.equals(OntologyVocabulary.seriesContainerOf.name())){
			return seriesContainerOf();
		}
		else if(vocabulary.equals(OntologyVocabulary.hostInstitution.name())){
			return hostInstitution();
		}
		else if(vocabulary.equals(OntologyVocabulary.continuationOfWork.name())){
			return continuationOfWork();
		}
		else if(vocabulary.equals(OntologyVocabulary.continuedByWork.name())){
			return continuedByWork();
		}
		else if(vocabulary.equals(OntologyVocabulary.supplementToWork.name())){
			return supplementToWork();
		}
		else if(vocabulary.equals(OntologyVocabulary.supplementWork.name())){
			return supplementWork();
		}
		else if(vocabulary.equals(OntologyVocabulary.complementedByWork.name())){
			return complementedByWork();
		}
		else if(vocabulary.equals(OntologyVocabulary.replacementInPartOfWork.name())){
			return replacementInPartOfWork();
		}
		else if(vocabulary.equals(OntologyVocabulary.replacedInPartByWork.name())){
			return replacedInPartByWork();
		}
		else if(vocabulary.equals(OntologyVocabulary.replacementOfWork.name())){
			return replacementOfWork();
		}
		else if(vocabulary.equals(OntologyVocabulary.augmentedByWork.name())){
			return augmentedByWork();
		}
		else if(vocabulary.equals(OntologyVocabulary.adaptedAsMotionPictureWork.name())){
			return adaptedAsMotionPictureWork();
		}
		else if(vocabulary.equals(OntologyVocabulary.adaptedAsGraphicNovelWork.name())){
			return adaptedAsGraphicNovelWork();
		}
		// EXPRESSION
		else if(vocabulary.equals(OntologyVocabulary.manifestationOfExpression.name())){
			return manifestationOfExpression();
		}
		else if(vocabulary.equals(OntologyVocabulary.augmentedByExpression.name())){
			return augmentedByExpression();
		}
		else if(vocabulary.equals(OntologyVocabulary.translatedAs.name())){
			return translatedAs();
		}
		else if(vocabulary.equals(OntologyVocabulary.translationOf.name())){
			return translationOf();
		}
		else if(vocabulary.equals(OntologyVocabulary.translator.name())){
			return translator();
		}
		else if(vocabulary.equals(OntologyVocabulary.editor.name())){
			return editor();
		}
		else if(vocabulary.equals(OntologyVocabulary.arrangerOfMusic.name())){
			return arrangerOfMusic();
		}
		else if(vocabulary.equals(OntologyVocabulary.writerOfPreface.name())){
			return writerOfPreface();
		}
		else if(vocabulary.equals(OntologyVocabulary.writerOfPostface.name())){
			return writerOfPostface();
		}
		else if(vocabulary.equals(OntologyVocabulary.actor.name())){
			return actor();
		}
		else if(vocabulary.equals(OntologyVocabulary.performer.name())){
			return performer();
		}
		else if(vocabulary.equals(OntologyVocabulary.photographer.name())){
			return photographer();
		}
		else if(vocabulary.equals(OntologyVocabulary.programmer.name())){
			return programmer();
		}
		else if(vocabulary.equals(OntologyVocabulary.audioEngineer.name())){
			return audioEngineer();
		}
		else if(vocabulary.equals(OntologyVocabulary.editorOfMovingImageWork.name())){
			return editorOfMovingImageWork();
		}
		else if(vocabulary.equals(OntologyVocabulary.conductor.name())){
			return conductor();
		}
		else if(vocabulary.equals(OntologyVocabulary.cartographer.name())){
			return cartographer();
		}
		else if(vocabulary.equals(OntologyVocabulary.contributor.name())){
			return contributor();
		}
		else if(vocabulary.equals(OntologyVocabulary.commentator.name())){
			return commentator();
		}
		else if(vocabulary.equals(OntologyVocabulary.illustrator.name())){
			return illustrator();
		}
		else if(vocabulary.equals(OntologyVocabulary.narrator.name())){
			return narrator();
		}
		// MANIFESTATION
		else if(vocabulary.equals(OntologyVocabulary.publisher.name())){
			return publisher();
		}
		else if(vocabulary.equals(OntologyVocabulary.publisherLevel2.name())){
			return publisherLevel2();
		}
		else if(vocabulary.equals(OntologyVocabulary.placeOfPublication.name())){
			return placeOfPublication();
		}
		else if(vocabulary.equals(OntologyVocabulary.placeOfPublicationLevel2.name())){
			return placeOfPublicationLevel2();
		}
		else if(vocabulary.equals(OntologyVocabulary.manifestationExemplified.name())){
			return manifestationExemplified();
		}
		else if(vocabulary.equals(OntologyVocabulary.manifestationExemplifiedLevel2.name())){
			return manifestationExemplifiedLevel2();
		}
		else if(vocabulary.equals(OntologyVocabulary.containerOfManifestation.name())){
			return containerOfManifestation();
		}
		else if(vocabulary.equals(OntologyVocabulary.containedInManifestation.name())){
			return containedInManifestation();
		}
		else if(vocabulary.equals(OntologyVocabulary.alsoIssuedAs.name())){
			return alsoIssuedAs();
		}
		else if(vocabulary.equals(OntologyVocabulary.workManifested.name())){
			return workManifested();
		}
		// ITEM
		// ...
		// CORPORATE BODY
		else if(vocabulary.equals(OntologyVocabulary.locationOfConferenceEtc.name())){
			return locationOfConferenceEtc();
		}
		else if(vocabulary.equals(OntologyVocabulary.locationOfConferenceEtc2.name())){
			return locationOfConferenceEtc2();
		}
		// ALL
		else if(vocabulary.equals(OntologyVocabulary.hasAppellationLevel1.name())){
			return hasAppellationLevel1();
		}
		else if(vocabulary.equals(OntologyVocabulary.hasAppellationLevel2.name())){
			return hasAppellationLevel2();
		}
		else{
			return null;
		}
	}
	
	// WORK
	private static MigrationEntity work(){
		MigrationEntity e = new MigrationEntity();
		e.setIdentifier(OntologyVocabulary.WORK.name());
		e.setName("Work");
		e.setType(OntologyVocabulary.WORK.name());
		e.setUri(RDA+"/"+catClass+"/Work");
		e.setAlternateUri(RDA+"/"+catClass+"/"+"C10001");
		return e;
	}
	
	private static MigrationAttribute titleOfTheWork(){
		MigrationAttribute att = new MigrationAttribute();
		att.setIdentifier(OntologyVocabulary.titleOfTheWork.name());
		att.setName("titleOfTheWork");
		att.setType(OntologyVocabulary.titleOfTheWork.name());
		att.setUri(RDA+"/"+catWork+"/"+"titleOfTheWork");
		att.setAlternateUri(RDA+"/"+catWork+"/"+"P10088");
		return att;
	}
	
	private static MigrationAttribute variantTitleForTheWork(){
		MigrationAttribute att = new MigrationAttribute();
		att.setIdentifier(OntologyVocabulary.variantTitleForTheWork.name());
		att.setName("variantTitleForTheWork");
		att.setType(OntologyVocabulary.variantTitleForTheWork.name());
		att.setUri(RDA+"/"+catWork+"/"+"variantTitleForTheWork");
		att.setAlternateUri(RDA+"/"+catWork+"/"+"P10086");
		return att;
	}
	
	private static MigrationAttribute preferredTitleForTheWork(){
		MigrationAttribute att = new MigrationAttribute();
		att.setIdentifier(OntologyVocabulary.preferredTitleForTheWork.name());
		att.setName("preferredTitleForTheWork");
		att.setType(OntologyVocabulary.preferredTitleForTheWork.name());
		att.setUri(RDA+"/"+catWork+"/"+"preferredTitleForTheWork");
		att.setAlternateUri(RDA+"/"+catWork+"/"+"P10223");
		return att;
	}
	
	private static MigrationAttribute identifierForTheWork(){
		MigrationAttribute att = new MigrationAttribute();
		att.setIdentifier(OntologyVocabulary.identifierForTheWork.name());
		att.setName("identifierForTheWork");
		att.setType(OntologyVocabulary.identifierForTheWork.name());
		att.setUri(RDA+"/"+catWork+"/"+"identifierForTheWork");
		att.setAlternateUri(RDA+"/"+catWork+"/"+"P10002");
		return att;
	}
	
	private static MigrationAttribute otherDistinguishingCharacteristicOfTheWork(){
		MigrationAttribute att = new MigrationAttribute();
		att.setIdentifier(OntologyVocabulary.otherDistinguishingCharacteristicOfTheWork.name());
		att.setName("otherDistinguishingCharacteristicOfTheWork");
		att.setType(OntologyVocabulary.otherDistinguishingCharacteristicOfTheWork.name());
		att.setUri(RDA+"/"+catWork+"/"+"otherDistinguishingCharacteristicOfTheWork");
		att.setAlternateUri(RDA+"/"+catWork+"/"+"P10003");
		return att;
	}
	
	private static MigrationAttribute systemOfOrganization(){
		MigrationAttribute att = new MigrationAttribute();
		att.setIdentifier(OntologyVocabulary.systemOfOrganization.name());
		att.setName("systemOfOrganization");
		att.setType(OntologyVocabulary.systemOfOrganization.name());
		att.setUri(RDA+"/"+catWork+"/"+"systemOfOrganization");
		att.setAlternateUri(RDA+"/"+catWork+"/"+"P10084");
		return att;
	}
	
	private static MigrationAttribute dateOfWork(){
		MigrationAttribute att = new MigrationAttribute();
		att.setIdentifier(OntologyVocabulary.dateOfWork.name());
		att.setName("dateOfWork");
		att.setType(OntologyVocabulary.dateOfWork.name());
		att.setUri(RDA+"/"+catWork+"/"+"dateOfWork");
		att.setAlternateUri(RDA+"/"+catWork+"/"+"P10219");
		return att;
	}
	
	private static MigrationAttribute numberingOfPart(){
		MigrationAttribute att = new MigrationAttribute();
		att.setIdentifier(OntologyVocabulary.numberingOfPart.name());
		att.setName("numberingOfPart");
		att.setType(OntologyVocabulary.numberingOfPart.name());
		att.setUri(RDA+"/"+catWork+"/"+"numberingOfPart");
		att.setAlternateUri(RDA+"/"+catWork+"/"+"P10012");
		return att;
	}
	
	
	private static MigrationRelationship wholePartWorkRelationship(){
		MigrationRelationship r = new MigrationRelationship();
		r.setIdentifier(OntologyVocabulary.wholePartWorkRelationship.name());
		r.setName("wholePartWorkRelationship");
		r.setType(OntologyVocabulary.wholePartWorkRelationship.name());
		r.setUri(RDA+"/"+catWork+"/wholePartWorkRelationship");
		r.setAlternateUri(RDA+"/"+catWork+"/"+"P10232");
		return r;
	}
	
	private static MigrationRelationship containedInWork(){
		MigrationRelationship r = new MigrationRelationship();
		r.setIdentifier(OntologyVocabulary.containedInWork.name());
		r.setName("containedInWork");
		r.setType(OntologyVocabulary.containedInWork.name());
		r.setUri(RDA+"/"+catWork+"/containedInWork");
		r.setAlternateUri(RDA+"/"+catWork+"/"+"P10019");
		return r;
	}
	
	private static MigrationRelationship containerOfWork(){
		MigrationRelationship r = new MigrationRelationship();
		r.setIdentifier(OntologyVocabulary.containerOfWork.name());
		r.setName("containerOfWork");
		r.setType(OntologyVocabulary.containerOfWork.name());
		r.setUri(RDA+"/"+catWork+"/containerOfWork");
		r.setAlternateUri(RDA+"/"+catWork+"/"+"P10147");
		return r;
	}
	
	private static MigrationRelationship relatedWork(){
		MigrationRelationship r = new MigrationRelationship();
		r.setIdentifier(OntologyVocabulary.relatedWork.name());
		r.setName("relatedWork");
		r.setType(OntologyVocabulary.relatedWork.name());
		r.setUri(RDA+"/"+catWork+"/relatedWork");
		r.setAlternateUri(RDA+"/"+catWork+"/"+"P10198");
		return r;
	}
	
	private static MigrationRelationship creator(){
		MigrationRelationship r = new MigrationRelationship();
		r.setIdentifier(OntologyVocabulary.creator.name());
		r.setName("creator");
		r.setType(OntologyVocabulary.creator.name());
		r.setUri(RDA+"/"+catWork+"/"+"creator");
		r.setAlternateUri(RDA+"/"+catWork+"/"+"P10065");
		return r;
	}
	
	private static MigrationRelationship author(){
		MigrationRelationship r = new MigrationRelationship();
		r.setIdentifier(OntologyVocabulary.author.name());
		r.setName("author");
		r.setType(OntologyVocabulary.author.name());
		r.setUri(RDA+"/"+catWork+"/"+"author");
		r.setAlternateUri(RDA+"/"+catWork+"/"+"P10061");
		return r;
	}
	
	private static MigrationRelationship degreeSupervisor(){
		MigrationRelationship r = new MigrationRelationship();
		r.setIdentifier(OntologyVocabulary.degreeSupervisor.name());
		r.setName("degreeSupervisor");
		r.setType(OntologyVocabulary.degreeSupervisor.name());
		r.setUri(RDA+"/"+catWork+"/"+"degreeSupervisor");
		r.setAlternateUri(RDA+"/"+catWork+"/"+"P10041");
		return r;
	}
	
	
	
	private static MigrationRelationship composer(){
		MigrationRelationship r = new MigrationRelationship();
		r.setIdentifier(OntologyVocabulary.composer.name());
		r.setName("composer");
		r.setType(OntologyVocabulary.composer.name());
		r.setUri(RDA+"/"+catWork+"/"+"composer");
		r.setAlternateUri(RDA+"/"+catWork+"/"+"P10053");
		return r;
	}
	
	private static MigrationRelationship librettist(){
		MigrationRelationship r = new MigrationRelationship();
		r.setIdentifier(OntologyVocabulary.librettist.name());
		r.setName("librettist");
		r.setType(OntologyVocabulary.librettist.name());
		r.setUri(RDA+"/"+catWork+"/"+"librettist");
		r.setAlternateUri(RDA+"/"+catWork+"/"+"P10205");
		return r;
	}
	
	private static MigrationRelationship lyricist(){
		MigrationRelationship r = new MigrationRelationship();
		r.setIdentifier(OntologyVocabulary.lyricist.name());
		r.setName("lyricist");
		r.setType(OntologyVocabulary.lyricist.name());
		r.setUri(RDA+"/"+catWork+"/"+"lyricist");
		r.setAlternateUri(RDA+"/"+catWork+"/"+"P10205");
		return r;
	}
	
	private static MigrationRelationship director(){
		MigrationRelationship r = new MigrationRelationship();
		r.setIdentifier(OntologyVocabulary.director.name());
		r.setName("director");
		r.setType(OntologyVocabulary.director.name());
		r.setUri(RDA+"/"+catWork+"/"+"director");
		r.setAlternateUri(RDA+"/"+catWork+"/"+"P10066");
		return r;
	}
	
	private static MigrationRelationship inSeries(){
		MigrationRelationship r = new MigrationRelationship();
		r.setIdentifier(OntologyVocabulary.inSeries.name());
		r.setName("inSeries");
		r.setType(OntologyVocabulary.inSeries.name());
		r.setUri(RDA+"/"+catWork+"/"+"inSeries");
		r.setAlternateUri(RDA+"/"+catWork+"/"+"P10102");
		return r;
	}
	
	private static MigrationRelationship otherPFCWork(){
		MigrationRelationship r = new MigrationRelationship();
		r.setIdentifier(OntologyVocabulary.otherPFCWork.name());
		r.setName("otherPFCWork");
		r.setType(OntologyVocabulary.otherPFCWork.name());
		r.setUri(RDA+"/"+catWork+"/"+"otherPFCWork");
		r.setAlternateUri(RDA+"/"+catWork+"/"+"P10047");
		return r;
	}
	
	private static MigrationRelationship subjectRelationship(){
		MigrationRelationship r = new MigrationRelationship();
		r.setIdentifier(OntologyVocabulary.subjectRelationship.name());
		r.setName("subjectRelationship");
		r.setType(OntologyVocabulary.subjectRelationship.name());
		r.setUri(RDA+"/"+catWork+"/"+"subjectRelationship");
		r.setAlternateUri(RDA+"/"+catWork+"/"+"P10256");
		return r;
	}
	
	private static MigrationRelationship expressionOfWork(){
		MigrationRelationship r = new MigrationRelationship();
		r.setIdentifier(OntologyVocabulary.expressionOfWork.name());
		r.setName("expressionOfWork");
		r.setType(OntologyVocabulary.expressionOfWork.name());
		r.setUri(RDA+"/"+catWork+"/"+"expressionOfWork");
		r.setAlternateUri(RDA+"/"+catWork+"/"+"P10078");
		return r;
	}
	
	private static MigrationRelationship seriesContainerOf(){
		MigrationRelationship r = new MigrationRelationship();
		r.setIdentifier(OntologyVocabulary.seriesContainerOf.name());
		r.setName("seriesContainerOf");
		r.setType(OntologyVocabulary.seriesContainerOf.name());
		r.setUri(RDA+"/"+catWork+"/"+"seriesContainerOf");
		r.setAlternateUri(RDA+"/"+catWork+"/"+"P10141");
		return r;
	}
	
	private static MigrationRelationship hostInstitution(){
		MigrationRelationship r = new MigrationRelationship();
		r.setIdentifier(OntologyVocabulary.hostInstitution.name());
		r.setName("hostInstitution");
		r.setType(OntologyVocabulary.hostInstitution.name());
		r.setUri(RDA+"/"+catWork+"/"+"hostInstitution");
		r.setAlternateUri(RDA+"/"+catWork+"/"+"P10007");
		return r;
	}
	
	private static MigrationRelationship continuationOfWork(){
		MigrationRelationship r = new MigrationRelationship();
		r.setIdentifier(OntologyVocabulary.continuationOfWork.name());
		r.setName("continuationOfWork");
		r.setType(OntologyVocabulary.continuationOfWork.name());
		r.setUri(RDA+"/"+catWork+"/"+"continuationOfWork");
		r.setAlternateUri(RDA+"/"+catWork+"/"+"P10226");
		return r;
	}
	
	private static MigrationRelationship continuedByWork(){
		MigrationRelationship r = new MigrationRelationship();
		r.setIdentifier(OntologyVocabulary.continuedByWork.name());
		r.setName("continuedByWork");
		r.setType(OntologyVocabulary.continuedByWork.name());
		r.setUri(RDA+"/"+catWork+"/"+"continuedByWork");
		r.setAlternateUri(RDA+"/"+catWork+"/"+"P10191");
		return r;
	}
	
	private static MigrationRelationship supplementToWork(){
		MigrationRelationship r = new MigrationRelationship();
		r.setIdentifier(OntologyVocabulary.supplementToWork.name());
		r.setName("supplementToWork");
		r.setType(OntologyVocabulary.supplementToWork.name());
		r.setUri(RDA+"/"+catWork+"/"+"supplementToWork");
		r.setAlternateUri(RDA+"/"+catWork+"/"+"P10154");
		return r;
	}
	
	private static MigrationRelationship supplementWork(){
		MigrationRelationship r = new MigrationRelationship();
		r.setIdentifier(OntologyVocabulary.supplementWork.name());
		r.setName("supplementWork");
		r.setType(OntologyVocabulary.supplementWork.name());
		r.setUri(RDA+"/"+catWork+"/"+"supplementWork");
		r.setAlternateUri(RDA+"/"+catWork+"/"+"P10172");
		return r;
	}
	
	private static MigrationRelationship complementedByWork(){
		MigrationRelationship r = new MigrationRelationship();
		r.setIdentifier(OntologyVocabulary.complementedByWork.name());
		r.setName("complementedByWork");
		r.setType(OntologyVocabulary.complementedByWork.name());
		r.setUri(RDA+"/"+catWork+"/"+"complementedByWork");
		r.setAlternateUri(RDA+"/"+catWork+"/"+"P10103");
		return r;
	}
	
	private static MigrationRelationship replacementInPartOfWork(){
		MigrationRelationship r = new MigrationRelationship();
		r.setIdentifier(OntologyVocabulary.replacementInPartOfWork.name());
		r.setName("replacementInPartOfWork");
		r.setType(OntologyVocabulary.replacementInPartOfWork.name());
		r.setUri(RDA+"/"+catWork+"/"+"replacementInPartOfWork");
		r.setAlternateUri(RDA+"/"+catWork+"/"+"P10206");
		return r;
	}
	
	private static MigrationRelationship replacedInPartByWork(){
		MigrationRelationship r = new MigrationRelationship();
		r.setIdentifier(OntologyVocabulary.replacedInPartByWork.name());
		r.setName("replacedInPartByWork");
		r.setType(OntologyVocabulary.replacedInPartByWork.name());
		r.setUri(RDA+"/"+catWork+"/"+"replacedInPartByWork");
		r.setAlternateUri(RDA+"/"+catWork+"/"+"P10021");
		return r;
	}
	
	private static MigrationRelationship replacementOfWork(){
		MigrationRelationship r = new MigrationRelationship();
		r.setIdentifier(OntologyVocabulary.replacementOfWork.name());
		r.setName("replacementOfWork");
		r.setType(OntologyVocabulary.replacementOfWork.name());
		r.setUri(RDA+"/"+catWork+"/"+"replacementOfWork");
		r.setAlternateUri(RDA+"/"+catWork+"/"+"P10207");
		return r;
	}
	
	private static MigrationRelationship augmentedByWork(){
		MigrationRelationship r = new MigrationRelationship();
		r.setIdentifier(OntologyVocabulary.augmentedByWork.name());
		r.setName("augmentedByWork");
		r.setType(OntologyVocabulary.augmentedByWork.name());
		r.setUri(RDA+"/"+catWork+"/"+"augmentedByWork");
		r.setAlternateUri(RDA+"/"+catWork+"/"+"P10108");
		return r;
	}
	
	private static MigrationRelationship adaptedAsMotionPictureWork(){
		MigrationRelationship r = new MigrationRelationship();
		r.setIdentifier(OntologyVocabulary.adaptedAsMotionPictureWork.name());
		r.setName("adaptedAsMotionPictureWork");
		r.setType(OntologyVocabulary.adaptedAsMotionPictureWork.name());
		r.setUri(RDA+"/"+catWork+"/"+"adaptedAsMotionPictureWork");
		r.setAlternateUri(RDA+"/"+catWork+"/"+"P10025");
		return r;
	}
	
	private static MigrationRelationship adaptedAsGraphicNovelWork(){
		MigrationRelationship r = new MigrationRelationship();
		r.setIdentifier(OntologyVocabulary.adaptedAsGraphicNovelWork.name());
		r.setName("adaptedAsGraphicNovelWork");
		r.setType(OntologyVocabulary.adaptedAsGraphicNovelWork.name());
		r.setUri(RDA+"/"+catWork+"/"+"adaptedAsGraphicNovelWork");
		r.setAlternateUri(RDA+"/"+catWork+"/"+"P10251");
		return r;
	}
	
	
	// EXPRESSION
	private static MigrationEntity expression(){
		MigrationEntity e = new MigrationEntity();
		e.setIdentifier(OntologyVocabulary.EXPRESSION.name());
		e.setName("Expression");
		e.setType(OntologyVocabulary.EXPRESSION.name());
		e.setUri(RDA+"/"+catClass+"/"+"Expression");
		e.setAlternateUri(RDA+"/"+catClass+"/"+"C10006");
		return e;
	}
	
	private static MigrationAttribute identifierForTheExpression(){
		MigrationAttribute att = new MigrationAttribute();
		att.setIdentifier(OntologyVocabulary.identifierForTheExpression.name());
		att.setName("identifierForTheExpression");
		att.setType(OntologyVocabulary.identifierForTheExpression.name());
		att.setUri(RDA+"/"+catExpression+"/"+"identifierForTheExpression");
		att.setAlternateUri(RDA+"/"+catExpression+"/"+"P20002");
		return att;
	}
	
	private static MigrationAttribute languageOfExpression(){
		MigrationAttribute att = new MigrationAttribute();
		att.setIdentifier(OntologyVocabulary.languageOfExpression.name());
		att.setName("languageOfExpression");
		att.setType(OntologyVocabulary.languageOfExpression.name());
		att.setUri(RDA+"/"+catExpression+"/"+"languageOfExpression");
		att.setAlternateUri(RDA+"/"+catExpression+"/"+"P20006");
		return att;
	}
	
	private static MigrationAttribute contentType(){
		MigrationAttribute att = new MigrationAttribute();
		att.setIdentifier(OntologyVocabulary.contentType.name());
		att.setName("contentType");
		att.setType(OntologyVocabulary.contentType.name());
		att.setUri(RDA+"/"+catExpression+"/"+"contentType");
		att.setAlternateUri(RDA+"/"+catExpression+"/"+"P20001");
		return att;
	}
	
	
	private static MigrationAttribute summarizationOfTheContent(){
		MigrationAttribute att = new MigrationAttribute();
		att.setIdentifier(OntologyVocabulary.summarizationOfTheContent.name());
		att.setName("summarizationOfTheContent");
		att.setType(OntologyVocabulary.summarizationOfTheContent.name());
		att.setUri(RDA+"/"+catExpression+"/"+"summarizationOfTheContent");
		att.setAlternateUri(RDA+"/"+catExpression+"/"+"P20069");
		return att;
	}
	
	private static MigrationAttribute otherDistinguishingCharacteristicOfTheExpression(){
		MigrationAttribute att = new MigrationAttribute();
		att.setIdentifier(OntologyVocabulary.otherDistinguishingCharacteristicOfTheExpression.name());
		att.setName("otherDistinguishingCharacteristicOfTheExpression");
		att.setType(OntologyVocabulary.otherDistinguishingCharacteristicOfTheExpression.name());
		att.setUri(RDA+"/"+catExpression+"/"+"otherDistinguishingCharacteristicOfTheExpression");
		att.setAlternateUri(RDA+"/"+catExpression+"/"+"P20003");
		return att;
	}
	
	private static MigrationAttribute noteOnExpression(){
		MigrationAttribute att = new MigrationAttribute();
		att.setIdentifier(OntologyVocabulary.noteOnExpression.name());
		att.setName("noteOnExpression");
		att.setType(OntologyVocabulary.noteOnExpression.name());
		att.setUri(RDA+"/"+catExpression+"/"+"noteOnExpression");
		att.setAlternateUri(RDA+"/"+catExpression+"/"+"P20071");
		return att;
	}
	
	private static MigrationRelationship manifestationOfExpression(){
		MigrationRelationship r = new MigrationRelationship();
		r.setIdentifier(OntologyVocabulary.manifestationOfExpression.name());
		r.setName("manifestationOfExpression");
		r.setType(OntologyVocabulary.manifestationOfExpression.name());
		r.setUri(RDA+"/"+catExpression+"/"+"manifestationOfExpression");
		r.setAlternateUri(RDA+"/"+catExpression+"/"+"P20059");
		return r;
	}
	
	private static MigrationRelationship augmentedByExpression(){
		MigrationRelationship r = new MigrationRelationship();
		r.setIdentifier(OntologyVocabulary.augmentedByExpression.name());
		r.setName("augmentedByExpression");
		r.setType(OntologyVocabulary.augmentedByExpression.name());
		r.setUri(RDA+"/"+catExpression+"/"+"augmentedByExpression");
		r.setAlternateUri(RDA+"/"+catExpression+"/"+"P20105");
		return r;
	}
	
	private static MigrationRelationship translatedAs(){
		MigrationRelationship r = new MigrationRelationship();
		r.setIdentifier(OntologyVocabulary.translatedAs.name());
		r.setName("translatedAs");
		r.setType(OntologyVocabulary.translatedAs.name());
		r.setUri(RDA+"/"+catExpression+"/"+"translatedAs");
		r.setAlternateUri(RDA+"/"+catExpression+"/"+"P20171");
		return r;
	}
	
	private static MigrationRelationship translationOf(){
		MigrationRelationship r = new MigrationRelationship();
		r.setIdentifier(OntologyVocabulary.translationOf.name());
		r.setName("translationOf");
		r.setType(OntologyVocabulary.translationOf.name());
		r.setUri(RDA+"/"+catExpression+"/"+"translationOf");
		r.setAlternateUri(RDA+"/"+catExpression+"/"+"P20141");
		return r;
	}
	
	
	private static MigrationRelationship translator(){
		MigrationRelationship r = new MigrationRelationship();
		r.setIdentifier(OntologyVocabulary.translator.name());
		r.setName("translator");
		r.setType(OntologyVocabulary.translator.name());
		r.setUri(RDA+"/"+catExpression+"/"+"translator");
		r.setAlternateUri(RDA+"/"+catExpression+"/"+"P20037");
		return r;
	}
	
	private static MigrationRelationship editor(){
		MigrationRelationship r = new MigrationRelationship();
		r.setIdentifier(OntologyVocabulary.editor.name());
		r.setName("editor");
		r.setType(OntologyVocabulary.editor.name());
		r.setUri(RDA+"/"+catExpression+"/"+"editor");
		r.setAlternateUri(RDA+"/"+catExpression+"/"+"P20048");
		return r;
	}
	
	private static MigrationRelationship arrangerOfMusic(){
		MigrationRelationship r = new MigrationRelationship();
		r.setIdentifier(OntologyVocabulary.arrangerOfMusic.name());
		r.setName("arrangerOfMusic");
		r.setType(OntologyVocabulary.arrangerOfMusic.name());
		r.setUri(RDA+"/"+catExpression+"/"+"arrangerOfMusic");
		r.setAlternateUri(RDA+"/"+catExpression+"/"+"P20029");
		return r;
	}
	
	
	
	private static MigrationRelationship writerOfPreface(){
		MigrationRelationship r = new MigrationRelationship();
		r.setIdentifier(OntologyVocabulary.writerOfPreface.name());
		r.setName("writerOfPreface");
		r.setType(OntologyVocabulary.writerOfPreface.name());
		r.setUri(RDA+"/"+catExpression+"/"+"writerOfPreface");
		r.setAlternateUri(RDA+"/"+catExpression+"/"+"P20041");
		return r;
	}
	
	private static MigrationRelationship writerOfPostface(){
		MigrationRelationship r = new MigrationRelationship();
		r.setIdentifier(OntologyVocabulary.writerOfPostface.name());
		r.setName("writerOfPostface");
		r.setType(OntologyVocabulary.writerOfPostface.name());
		r.setUri(RDA+"/"+catExpression+"/"+"writerOfPostface");
		r.setAlternateUri(RDA+"/"+catExpression+"/"+"P20238");
		return r;
	}
	
	private static MigrationRelationship actor(){
		MigrationRelationship r = new MigrationRelationship();
		r.setIdentifier(OntologyVocabulary.actor.name());
		r.setName("actor");
		r.setType(OntologyVocabulary.actor.name());
		r.setUri(RDA+"/"+catExpression+"/"+"actor");
		r.setAlternateUri(RDA+"/"+catExpression+"/"+"P20012");
		return r;
	}
	
	private static MigrationRelationship performer(){
		MigrationRelationship r = new MigrationRelationship();
		r.setIdentifier(OntologyVocabulary.performer.name());
		r.setName("performer");
		r.setType(OntologyVocabulary.performer.name());
		r.setUri(RDA+"/"+catExpression+"/"+"performer");
		r.setAlternateUri(RDA+"/"+catExpression+"/"+"P20039");
		return r;
	}
	
	private static MigrationRelationship photographer(){
		MigrationRelationship r = new MigrationRelationship();
		r.setIdentifier(OntologyVocabulary.photographer.name());
		r.setName("photographer");
		r.setType(OntologyVocabulary.photographer.name());
		r.setUri(RDA+"/"+catExpression+"/"+"photographer");
		r.setAlternateUri(RDA+"/"+catExpression+"/"+"P20288");
		return r;
	}
	
	private static MigrationRelationship programmer(){
		MigrationRelationship r = new MigrationRelationship();
		r.setIdentifier(OntologyVocabulary.programmer.name());
		r.setName("programmer");
		r.setType(OntologyVocabulary.programmer.name());
		r.setUri(RDA+"/"+catExpression+"/"+"programmer");
		r.setAlternateUri(RDA+"/"+catExpression+"/"+"P20280");
		return r;
	}
	
	private static MigrationRelationship audioEngineer(){
		MigrationRelationship r = new MigrationRelationship();
		r.setIdentifier(OntologyVocabulary.audioEngineer.name());
		r.setName("audioEngineer");
		r.setType(OntologyVocabulary.audioEngineer.name());
		r.setUri(RDA+"/"+catExpression+"/"+"audioEngineer");
		r.setAlternateUri(RDA+"/"+catExpression+"/"+"P20292");
		return r;
	}

	private static MigrationRelationship editorOfMovingImageWork(){
		MigrationRelationship r = new MigrationRelationship();
		r.setIdentifier(OntologyVocabulary.editorOfMovingImageWork.name());
		r.setName("editorOfMovingImageWork");
		r.setType(OntologyVocabulary.editorOfMovingImageWork.name());
		r.setUri(RDA+"/"+catExpression+"/"+"editorOfMovingImageWork");
		r.setAlternateUri(RDA+"/"+catExpression+"/"+"P20055");
		return r;
	}
	
	private static MigrationRelationship conductor(){
		MigrationRelationship r = new MigrationRelationship();
		r.setIdentifier(OntologyVocabulary.conductor.name());
		r.setName("conductor");
		r.setType(OntologyVocabulary.conductor.name());
		r.setUri(RDA+"/"+catExpression+"/"+"conductor");
		r.setAlternateUri(RDA+"/"+catExpression+"/"+"P20011");
		return r;
	}
	
	private static MigrationRelationship cartographer(){
		MigrationRelationship r = new MigrationRelationship();
		r.setIdentifier(OntologyVocabulary.cartographer.name());
		r.setName("cartographer");
		r.setType(OntologyVocabulary.cartographer.name());
		r.setUri(RDA+"/"+catExpression+"/"+"cartographer");
		r.setAlternateUri(RDA+"/"+catExpression+"/"+"P20042");
		return r;
	}
	
	
	
	private static MigrationRelationship contributor(){
		MigrationRelationship r = new MigrationRelationship();
		r.setIdentifier(OntologyVocabulary.contributor.name());
		r.setName("contributor");
		r.setType(OntologyVocabulary.contributor.name());
		r.setUri(RDA+"/"+catExpression+"/"+"contributor");
		r.setAlternateUri(RDA+"/"+catExpression+"/"+"P20053");
		return r;
	}
	
	private static MigrationRelationship commentator(){
		MigrationRelationship r = new MigrationRelationship();
		r.setIdentifier(OntologyVocabulary.commentator.name());
		r.setName("commentator");
		r.setType(OntologyVocabulary.commentator.name());
		r.setUri(RDA+"/"+catExpression+"/"+"commentator");
		r.setAlternateUri(RDA+"/"+catExpression+"/"+"P20021");
		return r;
	}
	
	private static MigrationRelationship illustrator(){
		MigrationRelationship r = new MigrationRelationship();
		r.setIdentifier(OntologyVocabulary.illustrator.name());
		r.setName("illustrator");
		r.setType(OntologyVocabulary.illustrator.name());
		r.setUri(RDA+"/"+catExpression+"/"+"illustrator");
		r.setAlternateUri(RDA+"/"+catExpression+"/"+"P20051");
		return r;
	}
	
	private static MigrationRelationship narrator(){
		MigrationRelationship r = new MigrationRelationship();
		r.setIdentifier(OntologyVocabulary.narrator.name());
		r.setName("narrator");
		r.setType(OntologyVocabulary.narrator.name());
		r.setUri(RDA+"/"+catExpression+"/"+"narrator");
		r.setAlternateUri(RDA+"/"+catExpression+"/"+"P20022");
		return r;
	}
	
	// MANIFESTATION
	
	private static MigrationEntity manifestation(){
		MigrationEntity e = new MigrationEntity();
		e.setIdentifier(OntologyVocabulary.MANIFESTATION.name());
		e.setName("Manifestation");
		e.setType(OntologyVocabulary.MANIFESTATION.name());
		e.setUri(RDA+"/"+catClass+"/"+"Manifestation");
		e.setAlternateUri(RDA+"/"+catClass+"/"+"C10007");
		return e;
	}
	
	private static MigrationEntity publication(){
		MigrationEntity e = new MigrationEntity();
		e.setIdentifier(OntologyVocabulary.PUBLICATION.name());
		e.setName("Publication");
		e.setType(OntologyVocabulary.PUBLICATION.name());
		e.setUri(RDA+"/"+catClass+"/"+"Publication");
		e.setAlternateUri(RDA+"/"+catClass+"/"+"C10007");
		return e;
	}
	
	private static MigrationAttribute identifierForTheManifestation(){
		MigrationAttribute att = new MigrationAttribute();
		att.setIdentifier(OntologyVocabulary.identifierForTheManifestation.name());
		att.setName("identifierForTheManifestation");
		att.setType(OntologyVocabulary.identifierForTheManifestation.name());
		att.setUri(RDA+"/"+catManifestation+"/"+"identifierForTheManifestation");
		att.setAlternateUri(RDA+"/"+catManifestation+"/"+"P30004");
		return att;
	}
	
	private static MigrationAttribute title(){
		MigrationAttribute att = new MigrationAttribute();
		att.setIdentifier(OntologyVocabulary.title.name());
		att.setName("title");
		att.setType(OntologyVocabulary.title.name());
		att.setUri(RDA+"/"+catManifestation+"/"+"title");
		att.setAlternateUri(RDA+"/"+catManifestation+"/"+"P30134");
		return att;
	}
	
	private static MigrationAttribute abbreviatedTitle(){
		MigrationAttribute att = new MigrationAttribute();
		att.setIdentifier(OntologyVocabulary.abbreviatedTitle.name());
		att.setName("abbreviatedTitle");
		att.setType(OntologyVocabulary.abbreviatedTitle.name());
		att.setUri(RDA+"/"+catManifestation+"/"+"abbreviatedTitle");
		att.setAlternateUri(RDA+"/"+catManifestation+"/"+"P30131");
		return att;
	}
	
	private static MigrationAttribute parallelTitleProper(){
		MigrationAttribute att = new MigrationAttribute();
		att.setIdentifier(OntologyVocabulary.parallelTitleProper.name());
		att.setName("parallelTitleProper");
		att.setType(OntologyVocabulary.parallelTitleProper.name());
		att.setUri(RDA+"/"+catManifestation+"/"+"parallelTitleProper");
		att.setAlternateUri(RDA+"/"+catManifestation+"/"+"P30203");
		return att;
	}
	
	private static MigrationAttribute keyTitle(){
		MigrationAttribute att = new MigrationAttribute();
		att.setIdentifier(OntologyVocabulary.keyTitle.name());
		att.setName("keyTitle");
		att.setType(OntologyVocabulary.keyTitle.name());
		att.setUri(RDA+"/"+catManifestation+"/"+"keyTitle");
		att.setAlternateUri(RDA+"/"+catManifestation+"/"+"P30209");
		return att;
	}
	
	private static MigrationAttribute variantTitle(){
		MigrationAttribute att = new MigrationAttribute();
		att.setIdentifier(OntologyVocabulary.variantTitle.name());
		att.setName("variantTitle");
		att.setType(OntologyVocabulary.variantTitle.name());
		att.setUri(RDA+"/"+catManifestation+"/"+"variantTitle");
		att.setAlternateUri(RDA+"/"+catManifestation+"/"+"P30128");
		return att;
	}
	
	private static MigrationAttribute otherTitleInformation(){
		MigrationAttribute att = new MigrationAttribute();
		att.setIdentifier(OntologyVocabulary.otherTitleInformation.name());
		att.setName("otherTitleInformation");
		att.setType(OntologyVocabulary.otherTitleInformation.name());
		att.setUri(RDA+"/"+catManifestation+"/"+"otherTitleInformation");
		att.setAlternateUri(RDA+"/"+catManifestation+"/"+"P30142");
		return att;
	}
	
	private static MigrationAttribute dateOfPublication(){
		MigrationAttribute att = new MigrationAttribute();
		att.setIdentifier(OntologyVocabulary.dateOfPublication.name());
		att.setName("dateOfPublication");
		att.setType(OntologyVocabulary.dateOfPublication.name());
		att.setUri(RDA+"/"+catManifestation+"/"+"dateOfPublication");
		att.setAlternateUri(RDA+"/"+catManifestation+"/"+"P30011");
		return att;
	}
	
	private static MigrationAttribute dateOfManufacture(){
		MigrationAttribute att = new MigrationAttribute();
		att.setIdentifier(OntologyVocabulary.dateOfManufacture.name());
		att.setName("dateOfManufacture");
		att.setType(OntologyVocabulary.dateOfManufacture.name());
		att.setUri(RDA+"/"+catManifestation+"/"+"dateOfManufacture");
		att.setAlternateUri(RDA+"/"+catManifestation+"/"+"P30010");
		return att;
	}
	
	private static MigrationAttribute extent(){
		MigrationAttribute att = new MigrationAttribute();
		att.setIdentifier(OntologyVocabulary.extent.name());
		att.setName("extent");
		att.setType(OntologyVocabulary.extent.name());
		att.setUri(RDA+"/"+catManifestation+"/"+"extent");
		att.setAlternateUri(RDA+"/"+catManifestation+"/"+"P30181");
		return att;
	}
	
	private static MigrationAttribute frequency(){
		MigrationAttribute att = new MigrationAttribute();
		att.setIdentifier(OntologyVocabulary.frequency.name());
		att.setName("frequency");
		att.setType(OntologyVocabulary.frequency.name());
		att.setUri(RDA+"/"+catManifestation+"/"+"frequency");
		att.setAlternateUri(RDA+"/"+catManifestation+"/"+"P30168");
		return att;
	}
	
	private static MigrationAttribute noteOnFrequency(){
		MigrationAttribute att = new MigrationAttribute();
		att.setIdentifier(OntologyVocabulary.noteOnFrequency.name());
		att.setName("noteOnFrequency");
		att.setType(OntologyVocabulary.noteOnFrequency.name());
		att.setUri(RDA+"/"+catManifestation+"/"+"noteOnFrequency");
		att.setAlternateUri(RDA+"/"+catManifestation+"/"+"P30056");
		return att;
	}
	
	private static MigrationAttribute noteOnNumberingOfSerials(){
		MigrationAttribute att = new MigrationAttribute();
		att.setIdentifier(OntologyVocabulary.noteOnNumberingOfSerials.name());
		att.setName("noteOnNumberingOfSerials");
		att.setType(OntologyVocabulary.noteOnNumberingOfSerials.name());
		att.setUri(RDA+"/"+catManifestation+"/"+"noteOnNumberingOfSerials");
		att.setAlternateUri(RDA+"/"+catManifestation+"/"+"P30062");
		return att;
	}
	
	private static MigrationAttribute noteOnExtentOfManifestation(){
		MigrationAttribute att = new MigrationAttribute();
		att.setIdentifier(OntologyVocabulary.noteOnExtentOfManifestation.name());
		att.setName("noteOnExtentOfManifestation");
		att.setType(OntologyVocabulary.noteOnExtentOfManifestation.name());
		att.setUri(RDA+"/"+catManifestation+"/"+"noteOnExtentOfManifestation");
		att.setAlternateUri(RDA+"/"+catManifestation+"/"+"P30061");
		return att;
	}
	
	
	private static MigrationAttribute dimensions(){
		MigrationAttribute att = new MigrationAttribute();
		att.setIdentifier(OntologyVocabulary.dimensions.name());
		att.setName("dimensions");
		att.setType(OntologyVocabulary.dimensions.name());
		att.setUri(RDA+"/"+catManifestation+"/"+"dimensions");
		att.setAlternateUri(RDA+"/"+catManifestation+"/"+"P30169");
		return att;
	}
	
	private static MigrationAttribute statementOfResponsibilityRelatingToTitleProper(){
		MigrationAttribute att = new MigrationAttribute();
		att.setIdentifier(OntologyVocabulary.statementOfResponsibilityRelatingToTitleProper.name());
		att.setName("statementOfResponsibilityRelatingToTitleProper");
		att.setType(OntologyVocabulary.statementOfResponsibilityRelatingToTitleProper.name());
		att.setUri(RDA+"/"+catManifestation+"/"+"statementOfResponsibilityRelatingToTitleProper");
		att.setAlternateUri(RDA+"/"+catManifestation+"/"+"P30105");
		return att;
	}
	
	private static MigrationAttribute manufacturersName(){
		MigrationAttribute att = new MigrationAttribute();
		att.setIdentifier(OntologyVocabulary.manufacturersName.name());
		att.setName("manufacturersName");
		att.setType(OntologyVocabulary.manufacturersName.name());
		att.setUri(RDA+"/"+catManifestation+"/"+"manufacturersName");
		att.setAlternateUri(RDA+"/"+catManifestation+"/"+"P30175");
		return att;
	}
	
	private static MigrationAttribute carrierType(){
		MigrationAttribute att = new MigrationAttribute();
		att.setIdentifier(OntologyVocabulary.carrierType.name());
		att.setName("carrierType");
		att.setType(OntologyVocabulary.carrierType.name());
		att.setUri(RDA+"/"+catManifestation+"/"+"carrierType");
		att.setAlternateUri(RDA+"/"+catManifestation+"/"+"P30001");
		return att;
	}
	
	private static MigrationAttribute noteOnCarrier(){
		MigrationAttribute att = new MigrationAttribute();
		att.setIdentifier(OntologyVocabulary.noteOnCarrier.name());
		att.setName("noteOnCarrier");
		att.setType(OntologyVocabulary.noteOnCarrier.name());
		att.setUri(RDA+"/"+catManifestation+"/"+"noteOnCarrier");
		att.setAlternateUri(RDA+"/"+catManifestation+"/"+"P30214");
		return att;
	}
	
	private static MigrationAttribute noteOnManifestation(){
		MigrationAttribute att = new MigrationAttribute();
		att.setIdentifier(OntologyVocabulary.noteOnManifestation.name());
		att.setName("noteOnManifestation");
		att.setType(OntologyVocabulary.noteOnManifestation.name());
		att.setUri(RDA+"/"+catManifestation+"/"+"noteOnManifestation");
		att.setAlternateUri(RDA+"/"+catManifestation+"/"+"P30137");
		return att;
	}
	
	private static MigrationAttribute editionStatement(){
		MigrationAttribute att = new MigrationAttribute();
		att.setIdentifier(OntologyVocabulary.editionStatement.name());
		att.setName("editionStatement");
		att.setType(OntologyVocabulary.editionStatement.name());
		att.setUri(RDA+"/"+catManifestation+"/"+"editionStatement");
		att.setAlternateUri(RDA+"/"+catManifestation+"/"+"P30107");
		return att;
	}
	
	private static MigrationAttribute numberingWithinSeries(){
		MigrationAttribute att = new MigrationAttribute();
		att.setIdentifier(OntologyVocabulary.numberingWithinSeries.name());
		att.setName("numberingWithinSeries");
		att.setType(OntologyVocabulary.numberingWithinSeries.name());
		att.setUri(RDA+"/"+catManifestation+"/"+"numberingWithinSeries");
		att.setAlternateUri(RDA+"/"+catManifestation+"/"+"P30014");
		return att;
	}
	
	private static MigrationAttribute termsOfAvailability() {
		MigrationAttribute att = new MigrationAttribute();
		att.setIdentifier(OntologyVocabulary.termsOfAvailability.name());
		att.setName("termsOfAvailability");
		att.setType(OntologyVocabulary.termsOfAvailability.name());
		att.setUri(RDA+"/"+catManifestation+"/"+"termsOfAvailability");
		att.setAlternateUri(RDA+"/"+catManifestation+"/"+"P30160");
		return att;
	}
	
	private static MigrationAttribute issnOfSeries() {
		MigrationAttribute att = new MigrationAttribute();
		att.setIdentifier(OntologyVocabulary.issnOfSeries.name());
		att.setName("issnOfSeries");
		att.setType(OntologyVocabulary.issnOfSeries.name());
		att.setUri(RDA+"/"+catManifestation+"/"+"issnOfSeries");
		att.setAlternateUri(RDA+"/"+catManifestation+"/"+"P30166");
		return att;
	}
	
	private static MigrationAttribute restrictionOnAccessToManifestation() {
		MigrationAttribute att = new MigrationAttribute();
		att.setIdentifier(OntologyVocabulary.restrictionOnAccessToManifestation.name());
		att.setName("restrictionOnAccessToManifestation");
		att.setType(OntologyVocabulary.restrictionOnAccessToManifestation.name());
		att.setUri(RDA+"/"+catManifestation+"/"+"restrictionOnAccessToManifestation");
		att.setAlternateUri(RDA+"/"+catManifestation+"/"+"P30145");
		return att;
	}
	
	private static MigrationAttribute noteOnTitle() {
		MigrationAttribute att = new MigrationAttribute();
		att.setIdentifier(OntologyVocabulary.noteOnTitle.name());
		att.setName("noteOnTitle");
		att.setType(OntologyVocabulary.noteOnTitle.name());
		att.setUri(RDA+"/"+catManifestation+"/"+"noteOnTitle");
		att.setAlternateUri(RDA+"/"+catManifestation+"/"+"P30063");
		return att;
	}
	
	private static MigrationAttribute noteOnStatementOfResponsibility() {
		MigrationAttribute att = new MigrationAttribute();
		att.setIdentifier(OntologyVocabulary.noteOnStatementOfResponsibility.name());
		att.setName("noteOnStatementOfResponsibility");
		att.setType(OntologyVocabulary.noteOnStatementOfResponsibility.name());
		att.setUri(RDA+"/"+catManifestation+"/"+"noteOnStatementOfResponsibility");
		att.setAlternateUri(RDA+"/"+catManifestation+"/"+"P30057");
		return att;
	}
	
	private static MigrationAttribute noteOnPublicationStatement() {
		MigrationAttribute att = new MigrationAttribute();
		att.setIdentifier(OntologyVocabulary.noteOnPublicationStatement.name());
		att.setName("noteOnPublicationStatement");
		att.setType(OntologyVocabulary.noteOnPublicationStatement.name());
		att.setUri(RDA+"/"+catManifestation+"/"+"noteOnPublicationStatement");
		att.setAlternateUri(RDA+"/"+catManifestation+"/"+"P30055");
		return att;
	}
	
	private static MigrationAttribute noteOnSeriesStatement() {
		MigrationAttribute att = new MigrationAttribute();
		att.setIdentifier(OntologyVocabulary.noteOnSeriesStatement.name());
		att.setName("noteOnSeriesStatement");
		att.setType(OntologyVocabulary.noteOnSeriesStatement.name());
		att.setUri(RDA+"/"+catManifestation+"/"+"noteOnSeriesStatement");
		att.setAlternateUri(RDA+"/"+catManifestation+"/"+"P30058");
		return att;
	}
	
	private static MigrationAttribute noteOnEditionStatement() {
		MigrationAttribute att = new MigrationAttribute();
		att.setIdentifier(OntologyVocabulary.noteOnEditionStatement.name());
		att.setName("noteOnEditionStatement");
		att.setType(OntologyVocabulary.noteOnEditionStatement.name());
		att.setUri(RDA+"/"+catManifestation+"/"+"noteOnEditionStatement");
		att.setAlternateUri(RDA+"/"+catManifestation+"/"+"P30064");
		return att;
	}
	
	private static MigrationAttribute otherTitleInformationOfSeries() {
		MigrationAttribute att = new MigrationAttribute();
		att.setIdentifier(OntologyVocabulary.otherTitleInformationOfSeries.name());
		att.setName("otherTitleInformationOfSeries");
		att.setType(OntologyVocabulary.otherTitleInformationOfSeries.name());
		att.setUri(RDA+"/"+catManifestation+"/"+"otherTitleInformationOfSeries");
		att.setAlternateUri(RDA+"/"+catManifestation+"/"+"P30143");
		return att;
	}
	
	private static MigrationAttribute detailsOfDigitalFileCharacteristic(){
		MigrationAttribute att = new MigrationAttribute();
		att.setIdentifier(OntologyVocabulary.detailsOfDigitalFileCharacteristic.name());
		att.setName("detailsOfDigitalFileCharacteristic");
		att.setType(OntologyVocabulary.detailsOfDigitalFileCharacteristic.name());
		att.setUri(RDA+"/"+catManifestation+"/"+"detailsOfDigitalFileCharacteristic");
		att.setAlternateUri(RDA+"/"+catManifestation+"/"+"P30221");
		return att;
	}
	
	private static MigrationAttribute duration(){
		MigrationAttribute att = new MigrationAttribute();
		att.setIdentifier(OntologyVocabulary.duration.name());
		att.setName("duration");
		att.setType(OntologyVocabulary.duration.name());
		att.setUri(DBPEDIA+"/"+"duration");
		return att;
	}
	
	private static MigrationAttribute videoFormat(){
		MigrationAttribute att = new MigrationAttribute();
		att.setIdentifier(OntologyVocabulary.videoFormat.name());
		att.setName("videoFormat");
		att.setType(OntologyVocabulary.videoFormat.name());
		att.setUri(RDA+"/"+catManifestation+"/"+"videoFormat");
		att.setAlternateUri(RDA+"/"+catManifestation+"/"+"P30104");
		return att;
	}
	
	private static MigrationRelationship publisher(){
		MigrationRelationship r = new MigrationRelationship();
		r.setIdentifier(OntologyVocabulary.publisher.name());
		r.setName("publisher");
		r.setType(OntologyVocabulary.publisher.name());
		r.setUri(RDA+"/"+catManifestation+"/"+"publisher");
		r.setAlternateUri(RDA+"/"+catManifestation+"/"+"P30083");
		return r;
	}
	
	private static MigrationRelationship publisherLevel2(){
		MigrationRelationship r = new MigrationRelationship();
		r.setIdentifier(OntologyVocabulary.publisherLevel2.name());
		r.setName("publisherLevel2");
		r.setType(OntologyVocabulary.publisherLevel2.name());
		r.setUri(RDA+"/"+catManifestation+"/"+"publisher");
		r.setAlternateUri(RDA+"/"+catManifestation+"/"+"P30083");
		r.setIsLevel2(true);
		return r;
	}
	
	private static MigrationRelationship placeOfPublication(){
		MigrationRelationship r = new MigrationRelationship();
		r.setIdentifier(OntologyVocabulary.placeOfPublication.name());
		r.setName("placeOfPublication");
		r.setType(OntologyVocabulary.placeOfPublication.name());
		r.setUri(RDA+"/"+catManifestation+"/placeOfPublication");
		r.setAlternateUri(RDA+"/"+catManifestation+"/"+"P30088");
		return r;
	}
	
	private static MigrationRelationship placeOfPublicationLevel2(){
		MigrationRelationship r = new MigrationRelationship();
		r.setIdentifier(OntologyVocabulary.placeOfPublicationLevel2.name());
		r.setName("placeOfPublicationLevel2");
		r.setType(OntologyVocabulary.placeOfPublicationLevel2.name());
		r.setUri(RDA+"/"+catManifestation+"/placeOfPublication");
		r.setAlternateUri(RDA+"/"+catManifestation+"/"+"P30088");
		r.setIsLevel2(true);
		return r;
	}
	
	private static MigrationRelationship manifestationExemplified(){
		MigrationRelationship r = new MigrationRelationship();
		r.setIdentifier(OntologyVocabulary.manifestationExemplified.name());
		r.setName("manifestationExemplified");
		r.setType(OntologyVocabulary.manifestationExemplified.name());
		r.setUri(RDA+"/"+catManifestation+"/manifestationExemplified");
		r.setAlternateUri(RDA+"/"+catManifestation+"/"+"P40049");
		return r;
	}
	
	private static MigrationRelationship manifestationExemplifiedLevel2(){
		MigrationRelationship r = new MigrationRelationship();
		r.setIdentifier(OntologyVocabulary.manifestationExemplifiedLevel2.name());
		r.setName("manifestationExemplifiedLevel2");
		r.setType(OntologyVocabulary.manifestationExemplifiedLevel2.name());
		r.setUri(RDA+"/"+catManifestation+"/manifestationExemplified");
		r.setAlternateUri(RDA+"/"+catManifestation+"/"+"P40049");
		r.setIsLevel2(true);
		return r;
	}
	
	private static MigrationRelationship containerOfManifestation(){
		MigrationRelationship r = new MigrationRelationship();
		r.setIdentifier(OntologyVocabulary.containerOfManifestation.name());
		r.setName("containerOfManifestation");
		r.setType(OntologyVocabulary.containerOfManifestation.name());
		r.setUri(RDA+"/"+catManifestation+"/containerOfManifestation");
		r.setAlternateUri(RDA+"/"+catManifestation+"/"+"P30033");
		return r;
	}
	
	private static MigrationRelationship containedInManifestation(){
		MigrationRelationship r = new MigrationRelationship();
		r.setIdentifier(OntologyVocabulary.containedInManifestation.name());
		r.setName("containedInManifestation");
		r.setType(OntologyVocabulary.containedInManifestation.name());
		r.setUri(RDA+"/"+catManifestation+"/containedInManifestation");
		r.setAlternateUri(RDA+"/"+catManifestation+"/"+"P30020");
		return r;
	}
	
	private static MigrationRelationship alsoIssuedAs(){
		MigrationRelationship r = new MigrationRelationship();
		r.setIdentifier(OntologyVocabulary.alsoIssuedAs.name());
		r.setName("alsoIssuedAs");
		r.setType(OntologyVocabulary.alsoIssuedAs.name());
		r.setUri(RDA+"/"+catManifestation+"/alsoIssuedAs");
		r.setAlternateUri(RDA+"/"+catManifestation+"/"+"P30026");
		return r;
	}
	
	private static MigrationRelationship workManifested(){
		MigrationRelationship r = new MigrationRelationship();
		r.setIdentifier(OntologyVocabulary.workManifested.name());
		r.setName("workManifested");
		r.setType(OntologyVocabulary.workManifested.name());
		r.setUri(RDA+"/"+catManifestation+"/workManifested");
		r.setAlternateUri(RDA+"/"+catManifestation+"/"+"P30135");
		return r;
	}
	
	// ITEM
	
	private static MigrationEntity item(){
		MigrationEntity e = new MigrationEntity();
		e.setIdentifier(OntologyVocabulary.ITEM.name());
		e.setName("Item");
		e.setType(OntologyVocabulary.ITEM.name());
		e.setUri(RDA+"/"+catClass+"/"+"Item");
		e.setAlternateUri(RDA+"/"+catClass+"/"+"C10003");
		return e;
	}
	
	private static MigrationAttribute identifierForTheItem(){
		MigrationAttribute att = new MigrationAttribute();
		att.setIdentifier(OntologyVocabulary.identifierForTheItem.name());
		att.setName("identifierForTheItem");
		att.setType(OntologyVocabulary.identifierForTheItem.name());
		att.setUri(RDA+"/"+catItem+"/"+"identifierForTheItem");
		att.setAlternateUri(RDA+"/"+catItem+"/"+"P40001");
		return att;
	}
	
	private static MigrationAttribute depositor(){
		MigrationAttribute att = new MigrationAttribute();
		att.setIdentifier(OntologyVocabulary.depositor.name());
		att.setName("depositor");
		att.setType(OntologyVocabulary.depositor.name());
		att.setUri(RDA+"/"+catItem+"/"+"depositor");
		att.setAlternateUri(RDA+"/"+catItem+"/"+"P40006");
		return att;
	}
	
	private static MigrationAttribute hasFingerprint(){
		MigrationAttribute att = new MigrationAttribute();
		att.setIdentifier(OntologyVocabulary.hasFingerprint.name());
		att.setName("hasFingerprint");
		att.setType(OntologyVocabulary.hasFingerprint.name());
		att.setUri(FRBRER+"/"+"hasFingerprint");
		att.setAlternateUri(FRBRER+"/"+"P3032");
		return att;
	}
	
	private static MigrationAttribute noteOnItem(){
		MigrationAttribute att = new MigrationAttribute();
		att.setIdentifier(OntologyVocabulary.noteOnItem.name());
		att.setName("noteOnItem");
		att.setType(OntologyVocabulary.noteOnItem.name());
		att.setUri(RDA+"/"+catItem+"/"+"noteOnItem");
		att.setAlternateUri(RDA+"/"+catItem+"/"+"P40028");
		return att;
	}
	
	private static MigrationAttribute restrictionOnAccessToItem(){
		MigrationAttribute att = new MigrationAttribute();
		att.setIdentifier(OntologyVocabulary.restrictionOnAccessToItem.name());
		att.setName("restrictionOnAccessToItem");
		att.setType(OntologyVocabulary.restrictionOnAccessToItem.name());
		att.setUri(RDA+"/"+catItem+"/"+"restrictionOnAccessToItem");
		att.setAlternateUri(RDA+"/"+catItem+"/"+"P40047");
		return att;
	}
	
	private static MigrationAttribute owner(){
		MigrationAttribute att = new MigrationAttribute();
		att.setIdentifier(OntologyVocabulary.owner.name());
		att.setName("owner");
		att.setType(OntologyVocabulary.owner.name());
		att.setUri(RDA+"/"+catItem+"/"+"owner");
		att.setAlternateUri(RDA+"/"+catItem+"/"+"P40021");
		return att;
	}
	
	
	
	// AGENT
	
	private static MigrationEntity agent(){
		MigrationEntity e = new MigrationEntity();
		e.setIdentifier(OntologyVocabulary.AGENT.name());
		e.setName("Agent");
		e.setType(OntologyVocabulary.AGENT.name());
		e.setUri(RDA+"/"+catClass+"/"+"Agent");
		e.setAlternateUri(RDA+"/"+catClass+"/"+"C10002");
		return e;
	}

	private static MigrationAttribute nameOfTheAgent(){
		MigrationAttribute att = new MigrationAttribute();
		att.setIdentifier(OntologyVocabulary.nameOfTheAgent.name());
		att.setName("nameOfTheAgent");
		att.setType(OntologyVocabulary.nameOfTheAgent.name());
		att.setUri(RDA+"/"+catUnconstraingned+"/"+"nameOfTheAgent");
		att.setAlternateUri(RDA+"/"+catUnconstraingned+"/"+"P60368");
		return att;
	}
	
	private static MigrationAttribute nameOfAgent(){
		MigrationAttribute att = new MigrationAttribute();
		att.setIdentifier(OntologyVocabulary.nameOfAgent.name());
		att.setName("nameOfAgent");
		att.setType(OntologyVocabulary.nameOfAgent.name());
		att.setUri(RDA+"/"+catUnconstraingned+"/"+"nameOfAgent");
		att.setAlternateUri(RDA+"/"+catUnconstraingned+"/"+"P60368");
		return att;
	}
	
	private static MigrationAttribute identifierForTheAgent(){
		MigrationAttribute att = new MigrationAttribute();
		att.setIdentifier(OntologyVocabulary.identifierForTheAgent.name());
		att.setName("identifierForTheAgent");
		att.setType(OntologyVocabulary.identifierForTheAgent.name());
		att.setUri(RDA+"/"+catUnconstraingned+"/"+"identifierForTheAgent");
		att.setAlternateUri(RDA+"/"+catUnconstraingned+"/"+"P60053");
		att.setIsDomainIdentifier(true);
		return att;
	}
	
	private static MigrationAttribute dateAssociatedWithTheAgent(){
		MigrationAttribute att = new MigrationAttribute();
		att.setIdentifier(OntologyVocabulary.dateAssociatedWithTheAgent.name());
		att.setName("dateAssociatedWithTheAgent");
		att.setType(OntologyVocabulary.dateAssociatedWithTheAgent.name());
		att.setUri(RDA+"/"+catUnconstraingned+"/"+"dateAssociatedWithTheAgent");
		att.setAlternateUri(RDA+"/"+catUnconstraingned+"/"+"P60324");
		return att;
	}
	
	private static MigrationAttribute otherDesignationAssociatedWithTheAgent(){
		MigrationAttribute att = new MigrationAttribute();
		att.setIdentifier(OntologyVocabulary.otherDesignationAssociatedWithTheAgent.name());
		att.setName("otherDesignationAssociatedWithTheAgent");
		att.setType(OntologyVocabulary.otherDesignationAssociatedWithTheAgent.name());
		att.setUri(RDA+"/"+catUnconstraingned+"/"+"otherDesignationAssociatedWithTheAgent");
		att.setAlternateUri(RDA+"/"+catUnconstraingned+"/"+"P60370");
		return att;
	}	

	// PERSON
	
	private static MigrationEntity person(){
		MigrationEntity e = new MigrationEntity();
		e.setIdentifier(OntologyVocabulary.PERSON.name());
		e.setName("Person");
		e.setType(OntologyVocabulary.PERSON.name());
		e.setUri(RDA+"/"+catClass+"/"+"Person");
		e.setAlternateUri(RDA+"/"+catClass+"/"+"C10004");
		return e;
	}
	
	
	private static MigrationAttribute nameOfThePerson(){
		MigrationAttribute att = new MigrationAttribute();
		att.setIdentifier(OntologyVocabulary.nameOfThePerson.name());
		att.setName("nameOfThePerson");
		att.setType(OntologyVocabulary.nameOfThePerson.name());
		att.setUri(RDA+"/"+catAgent+"/"+"nameOfThePerson");
		att.setAlternateUri(RDA+"/"+catAgent+"/"+"P50111");
		return att;
	}
	
	private static MigrationAttribute firstname(){
		MigrationAttribute att = new MigrationAttribute();
		att.setIdentifier(OntologyVocabulary.firstname.name());
		att.setName("firstName");
		att.setType(OntologyVocabulary.firstname.name());
		att.setUri(FOAF+"/firstName");
		return att;
	}
	
	private static MigrationAttribute lastname(){
		MigrationAttribute att = new MigrationAttribute();
		att.setIdentifier(OntologyVocabulary.lastname.name());
		att.setName("lastName");
		att.setType(OntologyVocabulary.lastname.name());
		att.setUri(FOAF+"/lastName");
		return att;
	}
	
	private static MigrationAttribute identifierForThePerson(){
		MigrationAttribute att = new MigrationAttribute();
		att.setIdentifier(OntologyVocabulary.identifierForThePerson.name());
		att.setName("identifierForThePerson");
		att.setType(OntologyVocabulary.identifierForThePerson.name());
		att.setUri(RDA+"/"+catAgent+"/"+"identifierForThePerson");
		att.setAlternateUri(RDA+"/"+catAgent+"/"+"P50094");
		att.setIsDomainIdentifier(true);
		return att;
	}
	
	private static MigrationAttribute dateAssociatedWithThePerson(){
		MigrationAttribute att = new MigrationAttribute();
		att.setIdentifier(OntologyVocabulary.dateAssociatedWithThePerson.name());
		att.setName("dateAssociatedWithThePerson");
		att.setType(OntologyVocabulary.dateAssociatedWithThePerson.name());
		att.setUri(RDA+"/"+catAgent+"/"+"dateAssociatedWithThePerson");
		att.setAlternateUri(RDA+"/"+catAgent+"/"+"P50107");
		return att;
	}
	
	private static MigrationAttribute otherDesignationAssociatedWithThePerson(){
		MigrationAttribute att = new MigrationAttribute();
		att.setIdentifier(OntologyVocabulary.otherDesignationAssociatedWithThePerson.name());
		att.setName("otherDesignationAssociatedWithThePerson");
		att.setType(OntologyVocabulary.otherDesignationAssociatedWithThePerson.name());
		att.setUri(RDA+"/"+catAgent+"/"+"otherDesignationAssociatedWithThePerson");
		att.setAlternateUri(RDA+"/"+catAgent+"/"+"P50108");
		return att;
	}	
	
	private static MigrationAttribute addressOfThePerson(){
		MigrationAttribute att = new MigrationAttribute();
		att.setIdentifier(OntologyVocabulary.addressOfThePerson.name());
		att.setName("addressOfThePerson");
		att.setType(OntologyVocabulary.addressOfThePerson.name());
		att.setUri(RDA+"/"+catAgent+"/"+"addressOfThePerson");
		att.setAlternateUri(RDA+"/"+catAgent+"/"+"P50114");
		return att;
	}
	
	
	// CORPORATE BODY
	private static MigrationEntity corporatebody(){
		MigrationEntity e = new MigrationEntity();
		e.setIdentifier(OntologyVocabulary.CORPORATEBODY.name());
		e.setName("Corporate Body");
		e.setType(OntologyVocabulary.CORPORATEBODY.name());
		e.setUri(RDA+"/"+catClass+"/"+"CorporateBody");
		e.setAlternateUri(RDA+"/"+catClass+"/"+"C10005");
		return e;
	}
	
	private static MigrationAttribute identifierForTheCorporateBody(){
		MigrationAttribute att = new MigrationAttribute();
		att.setIdentifier(OntologyVocabulary.identifierForTheCorporateBody.name());
		att.setName("identifierForTheCorporateBody");
		att.setType(OntologyVocabulary.identifierForTheCorporateBody.name());
		att.setUri(RDA+"/"+catAgent+"/"+"identifierForTheCorporateBody");
		att.setAlternateUri(RDA+"/"+catAgent+"/"+"P50006");
		att.setIsDomainIdentifier(true);
		return att;
	}
	
	private static MigrationAttribute nameOfTheCorporateBody(){
		MigrationAttribute att = new MigrationAttribute();
		att.setIdentifier(OntologyVocabulary.nameOfTheCorporateBody.name());
		att.setName("nameOfTheCorporateBody");
		att.setType(OntologyVocabulary.nameOfTheCorporateBody.name());
		att.setUri(RDA+"/"+catAgent+"/"+"nameOfTheCorporateBody");
		att.setAlternateUri(RDA+"/"+catAgent+"/"+"P50032");
		return att;
	}
	
	private static MigrationAttribute variantNameForTheCorporateBody(){
		MigrationAttribute att = new MigrationAttribute();
		att.setIdentifier(OntologyVocabulary.variantNameForTheCorporateBody.name());
		att.setName("variantNameForTheCorporateBody");
		att.setType(OntologyVocabulary.variantNameForTheCorporateBody.name());
		att.setUri(RDA+"/"+catAgent+"/"+"variantNameForTheCorporateBody");
		att.setAlternateUri(RDA+"/"+catAgent+"/"+"P50025");
		return att;
	}
	
	private static MigrationAttribute otherDesignationAssociatedWithTheCorporateBody(){
		MigrationAttribute att = new MigrationAttribute();
		att.setIdentifier(OntologyVocabulary.otherDesignationAssociatedWithTheCorporateBody.name());
		att.setName("otherDesignationAssociatedWithTheCorporateBody");
		att.setType(OntologyVocabulary.otherDesignationAssociatedWithTheCorporateBody.name());
		att.setUri(RDA+"/"+catAgent+"/"+"otherDesignationAssociatedWithTheCorporateBody");
		att.setAlternateUri(RDA+"/"+catAgent+"/"+"P50033");
		return att;
	}
	
	private static MigrationAttribute otherDesignation(){
		MigrationAttribute att = new MigrationAttribute();
		att.setIdentifier(OntologyVocabulary.otherDesignation.name());
		att.setName("otherDesignation");
		att.setType(OntologyVocabulary.otherDesignation.name());
		att.setUri(RDA+"/"+catAgent+"/"+"otherDesignation");
		att.setAlternateUri(RDA+"/"+catAgent+"/"+"P50239");
		return att;
	}
	
	private static MigrationAttribute addressOfTheCorporateBody(){
		MigrationAttribute att = new MigrationAttribute();
		att.setIdentifier(OntologyVocabulary.addressOfTheCorporateBody.name());
		att.setName("addressOfTheCorporateBody");
		att.setType(OntologyVocabulary.addressOfTheCorporateBody.name());
		att.setUri(RDA+"/"+catAgent+"/"+"addressOfTheCorporateBody");
		att.setAlternateUri(RDA+"/"+catAgent+"/"+"P50036");
		return att;
	}
	
	private static MigrationAttribute periodOfActivityOfTheCorporateBody(){
		MigrationAttribute att = new MigrationAttribute();
		att.setIdentifier(OntologyVocabulary.periodOfActivityOfTheCorporateBody.name());
		att.setName("periodOfActivityOfTheCorporateBody");
		att.setType(OntologyVocabulary.periodOfActivityOfTheCorporateBody.name());
		att.setUri(RDA+"/"+catAgent+"/"+"periodOfActivityOfTheCorporateBody");
		att.setAlternateUri(RDA+"/"+catAgent+"/"+"P50236");
		return att;
	}
	
	private static MigrationAttribute numberOfAConferenceEtc(){
		MigrationAttribute att = new MigrationAttribute();
		att.setIdentifier(OntologyVocabulary.numberOfAConferenceEtc.name());
		att.setName("numberOfAConferenceEtc");
		att.setType(OntologyVocabulary.numberOfAConferenceEtc.name());
		att.setUri(RDA+"/"+catAgent+"/"+"numberOfAConferenceEtc");
		att.setAlternateUri(RDA+"/"+catAgent+"/"+"P50019");
		return att;
	}
	
	private static MigrationRelationship locationOfConferenceEtc(){
		MigrationRelationship r = new MigrationRelationship();
		r.setIdentifier(OntologyVocabulary.locationOfConferenceEtc.name());
		r.setName("locationOfConferenceEtc");
		r.setType(OntologyVocabulary.locationOfConferenceEtc.name());
		r.setUri(RDA+"/"+catAgent+"/locationOfConferenceEtc");
		r.setAlternateUri(RDA+"/"+catAgent+"/"+"P50024");
		return r;
	}
	
	private static MigrationRelationship locationOfConferenceEtc2(){
		MigrationRelationship r = new MigrationRelationship();
		r.setIdentifier(OntologyVocabulary.locationOfConferenceEtc2.name());
		r.setName("locationOfConferenceEtc2");
		r.setType(OntologyVocabulary.locationOfConferenceEtc2.name());
		r.setUri(RDA+"/"+catAgent+"/locationOfConferenceEtc");
		r.setAlternateUri(RDA+"/"+catAgent+"/"+"P50024");
		r.setIsLevel2(true);
		return r;
	}
	

	// PLACE
	
	private static MigrationEntity place(){
		MigrationEntity e = new MigrationEntity();
		e.setIdentifier(OntologyVocabulary.PLACE.name());
		e.setName("Place");
		e.setType(OntologyVocabulary.PLACE.name());
		e.setUri(RDA+"/"+catClass+"/Place");
		e.setAlternateUri(RDA+"/"+catClass+"/"+"C10009");
		return e;
	}
	
	
	
	private static MigrationAttribute nameOfAPlace(){
		
		MigrationAttribute att = new MigrationAttribute();
		att.setIdentifier(OntologyVocabulary.nameOfAPlace.name());
		att.setName("nameOfAPlace");
		att.setType(OntologyVocabulary.nameOfAPlace.name());
		att.setUri(RDA+"/"+catPlace+"/nameOfAPlace");
		att.setAlternateUri(RDA+"/"+catPlace+"/"+"P70001");
		return att;
	}
	
	private static MigrationAttribute preferredNameForAPlace(){
		
		MigrationAttribute att = new MigrationAttribute();
		att.setIdentifier(OntologyVocabulary.preferredNameForAPlace.name());
		att.setName("preferredNameForAPlace");
		att.setType(OntologyVocabulary.preferredNameForAPlace.name());
		att.setUri(RDA+"/"+catPlace+"/preferredNameForAPlace");
		att.setAlternateUri(RDA+"/"+catPlace+"/"+"P70002");
		att.setIsDomainIdentifier(true);
		return att;
	}
	
	private static MigrationAttribute blockingKeyPlace(){
		MigrationAttribute att = new MigrationAttribute();
		att.setIdentifier(OntologyVocabulary.blockingKeyPlace.name());
		att.setName("blockingKeyPlace");
		att.setType(OntologyVocabulary.blockingKeyPlace.name());
		att.setUri(COM3T+"/"+"blockingKeyPlace");
		return att;
	}
	
	private static MigrationAttribute blockingKeyWork(){
		MigrationAttribute att = new MigrationAttribute();
		att.setIdentifier(OntologyVocabulary.blockingKeyWork.name());
		att.setName("blockingKeyWork");
		att.setType(OntologyVocabulary.blockingKeyWork.name());
		att.setUri(COM3T+"/"+"blockingKeyWork");
		return att;
	}
	
	private static MigrationAttribute country(){
		
		MigrationAttribute att = new MigrationAttribute();
		att.setIdentifier(OntologyVocabulary.country.name());
		att.setName("country");
		att.setType(OntologyVocabulary.country.name());
		att.setUri(DBPEDIA+"/"+"country");
		return att;
	}
	
	// THEMA
	
	private static MigrationEntity thema(){
		MigrationEntity e = new MigrationEntity();
		e.setIdentifier(OntologyVocabulary.THEMA.name());
		e.setName("Thema");
		e.setType(OntologyVocabulary.THEMA.name());
		e.setUri(FRSAD +"/"+ "Thema");
		e.setAlternateUri(FRSAD +"/"+ "C1001");
		return e;
	}
	
	private static MigrationAttribute hasTypeOfThema(){
		MigrationAttribute att = new MigrationAttribute();
		att.setIdentifier(OntologyVocabulary.hasTypeOfThema.name());
		att.setName("hasTypeOfThema");
		att.setType(OntologyVocabulary.hasTypeOfThema.name());
		att.setUri(FRSAD +"/"+ "hasTypeOfThema");
		att.setAlternateUri(FRSAD +"/"+ "P3001");
		att.setIsDomainIdentifier(true);
		return att;
	}
	
	private static MigrationRelationship hasAppellationLevel1(){
		MigrationRelationship r = new MigrationRelationship();
		r.setIdentifier(OntologyVocabulary.hasAppellationLevel1.name());
		r.setName("hasAppellationLevel1");
		r.setType(OntologyVocabulary.hasAppellationLevel1.name());
		r.setUri(FRSAD+"/"+"hasAppellation");
		r.setAlternateUri(FRSAD +"/"+ "P2003");
		return r;
	}
	
	private static MigrationRelationship hasAppellationLevel2(){
		MigrationRelationship r = new MigrationRelationship();
		r.setIdentifier(OntologyVocabulary.hasAppellationLevel2.name());
		r.setName("hasAppellationLevel2");
		r.setType(OntologyVocabulary.hasAppellationLevel2.name());
		r.setUri(FRSAD+"/"+"hasAppellation");
		r.setAlternateUri(FRSAD +"/"+ "P2003");
		r.setIsLevel2(true);
		return r;
	}
	
	// NOMEN

	private static MigrationEntity nomen(){
		MigrationEntity e = new MigrationEntity();
		e.setIdentifier(OntologyVocabulary.NOMEN.name());
		e.setName("Nomen");
		e.setType(OntologyVocabulary.NOMEN.name());
		e.setUri(FRSAD +"/"+ "Nomen");
		e.setAlternateUri(FRSAD +"/"+ "C1002");
		return e;
	}
	
	private static MigrationAttribute hasTypeOfNomen(){
		
		MigrationAttribute att = new MigrationAttribute();
		att.setIdentifier(OntologyVocabulary.hasTypeOfNomen.name());
		att.setName("hasTypeOfNomen");
		att.setType(OntologyVocabulary.hasTypeOfNomen.name());
		att.setUri(FRSAD +"/"+ "hasTypeOfNomen");
		att.setAlternateUri(FRSAD +"/"+ "P3003");
		return att;
	}
	
	private static MigrationAttribute hasFormOfNomen(){
		
		MigrationAttribute att = new MigrationAttribute();
		att.setIdentifier(OntologyVocabulary.hasFormOfNomen.name());
		att.setName("hasFormOfNomen");
		att.setType(OntologyVocabulary.hasFormOfNomen.name());
		att.setUri(FRSAD +"/"+ "hasFormOfNomen");
		att.setAlternateUri(FRSAD +"/"+ "P3010");
		return att;
	}
	
	private static MigrationAttribute hasLanguageOfNomen(){
		
		MigrationAttribute att = new MigrationAttribute();
		att.setIdentifier(OntologyVocabulary.hasLanguageOfNomen.name());
		att.setName("hasLanguageOfNomen");
		att.setType(OntologyVocabulary.hasLanguageOfNomen.name());
		att.setUri(FRSAD +"/"+ "hasLanguageOfNomen");
		att.setAlternateUri(FRSAD +"/"+ "P3007");
		return att;
	}
	
	private static MigrationAttribute prefLabel(){
		
		MigrationAttribute att = new MigrationAttribute();
		att.setIdentifier(OntologyVocabulary.prefLabel.name());
		att.setName("prefLabel");
		att.setType(OntologyVocabulary.prefLabel.name());
		att.setUri(SKOS+"#"+"prefLabel");
		att.setIsDomainIdentifier(true);
		return att;
	}

	// PROCESSING DATA
	
	private static MigrationAttribute processingWorkDedupKey(){
		
		MigrationAttribute att = new MigrationAttribute();
		att.setIdentifier(OntologyVocabulary.processingWorkDedupKey.name());
		att.setName("processingWorkDedupKey");
		att.setType(OntologyVocabulary.processingWorkDedupKey.name());
		att.setUri(COM3T+"/"+"processingWorkDedupKey");
		att.setIsDomainIdentifier(true);
		return att;
	}
	
	private static MigrationAttribute processingExpressionDedupKey(){
		
		MigrationAttribute att = new MigrationAttribute();
		att.setIdentifier(OntologyVocabulary.processingExpressionDedupKey.name());
		att.setName("processingExpressionDedupKey");
		att.setType(OntologyVocabulary.processingExpressionDedupKey.name());
		att.setUri(COM3T+"/"+"processingExpressionDedupKey");
		att.setIsDomainIdentifier(true);
		return att;
	}
	
	// TODO specific
	private static MigrationAttribute recordKey(){
		MigrationAttribute att = new MigrationAttribute();
		att.setIdentifier(OntologyVocabulary.recordKey.name());
		att.setName("recordKey");
		att.setType(OntologyVocabulary.recordKey.name());
		att.setUri(RDA+"/"+catUnconstraingned+"/"+"recordKey");
		return att;
	}
	
	// Specific methods
	
	public static Collection<String> getAllNamedClass(){
		LinkedList<String> namedClass = new LinkedList<String>();
		namedClass.add(OntologyVocabulary.WORK.name());
		namedClass.add(OntologyVocabulary.PERSON.name());
		namedClass.add(OntologyVocabulary.AGENT.name());
		namedClass.add(OntologyVocabulary.EXPRESSION.name());
		namedClass.add(OntologyVocabulary.CORPORATEBODY.name());
		namedClass.add(OntologyVocabulary.PLACE.name());
		namedClass.add(OntologyVocabulary.THEMA.name());
		namedClass.add(OntologyVocabulary.NOMEN.name());
		namedClass.add(OntologyVocabulary.MANIFESTATION.name());
		namedClass.add(OntologyVocabulary.PUBLICATION.name());
		namedClass.add(OntologyVocabulary.ITEM.name());
		return namedClass;
	}

}
