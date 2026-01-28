package com.senolys.com3t.migration.model.condition;

import java.util.ArrayList;
import java.util.List;

import com.senolys.com3t.input.analysis.function.Function;
import com.senolys.com3t.migration.model.operator.IfOp;
import com.senolys.com3t.migration.model.operator.Unless;

public class ConditionRepository {
	
	public static List<Function> getAllOperators(){
		
		List<Function> result = new ArrayList<Function>();
		result.add(new IfOp());
		result.add(new Unless());
		return result;
	}
	
	public static List<Function> getAllTests(){
		
		List<Function> result = new ArrayList<Function>();
		result.add( new Exist());
		return result;
	}
	

	public static Function buildOperatorFromName(String name){
		switch(name){
		case IfOp.name:
			return new IfOp();
		case Unless.name:
			return new Unless();
		default:
			return null;
		}
	}
	
	public static Function buildTestFromName(String name){
		switch(name){
		case Exist.name:
			return new Exist();
		case PrintResourceType.name:
			return new PrintResourceType();
		case JournalResourceType.name:
			return new JournalResourceType();	
		case ArticleResourceType.name:
			return new ArticleResourceType();	
		case BaseResourceType.name:
			return new BaseResourceType();
		case BulletinResourceType.name:
			return new BulletinResourceType();	
		case LegisResourceType.name:
			return new LegisResourceType();		
		case ChapterResourceType.name:
			return new ChapterResourceType();	
		case RecommendationResourceType.name:
			return new RecommendationResourceType();
		case MultimediaResourceType.name:
			return new MultimediaResourceType();	
		case TranslationDetection.name:
			return new TranslationDetection();
		case IntroductionDetection.name:
			return new IntroductionDetection();
		case IllustrationDetection.name:
			return new IllustrationDetection();
		case AdaptationDetection.name:
			return new AdaptationDetection();	
		case AdaptationMotionPicture.name:
			return new AdaptationMotionPicture();	
		case AdaptationGraphicNovel.name:
			return new AdaptationGraphicNovel();	
		default:
			return null;
		}
	}

}
