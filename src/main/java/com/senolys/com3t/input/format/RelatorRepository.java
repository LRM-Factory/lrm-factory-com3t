package com.senolys.com3t.input.format;

public class RelatorRepository {

	public static RelatorVocabulary getByCode(String code){
		
		switch(code){
			case "005": 
			case "act":
			case "actor":
				return RelatorVocabulary.actor;
			case "010":
			case "adp":
			case "adapter":
				return RelatorVocabulary.adapter;
			case "070":
			case "aut":
			case "author":
				return RelatorVocabulary.author;
			case "080":
			case "aui":
				return RelatorVocabulary.author_of_introduction;
			case "205":
			case "clb":
			case "collaborator":
			case "contributor":
				return RelatorVocabulary.collaborator;
			case "210":
			case "cmm":
			case "commentator":
				return RelatorVocabulary.commentator;
			case "212":
			case "cwt":
				return RelatorVocabulary.commentator_text;
			case "220":
			case "com":
			case "compiler":
				return RelatorVocabulary.compiler;
			case "300":
			case "drt":
			case "director":
				return RelatorVocabulary.director;
			case "340":
			case "edt":
			case "editor":
				return RelatorVocabulary.editor;
			case "440":
			case "ill":
			case "illustrator":
				return RelatorVocabulary.illustrator;
			case "450":
			case "ins":
			case "inscriber":
				return RelatorVocabulary.inscriber;
			case "460":
			case "ive": 
			case "interviewee": 
				return RelatorVocabulary.interviewee;
			case "470":
			case "ivr":
			case "interviewer":
				return RelatorVocabulary.interviewer;
			case "550":
			case "nrt":
			case "narrator":
				return RelatorVocabulary.narrator;
			case "570":
			case "oth":
			case "other":
				return RelatorVocabulary.other;
			case "650":
			case "pbl": 
			case "publisher": 
				return RelatorVocabulary.publisher;
			case "651":
			case "pbd":
				return RelatorVocabulary.publishing_director;
			case "730":
			case "trl":
			case "translator":
				return RelatorVocabulary.translator;
			default:
				return null;
				
		}

	}
}
