package com.senolys.com3t.input.analysis.function.view;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import com.senolys.com3t.input.analysis.function.Function;
import com.senolys.com3t.input.format.MetadataVocabulary;
import com.senolys.com3t.input.format.RelatorRepository;
import com.senolys.com3t.input.format.RelatorVocabulary;

/**
 * Function of a View to be used to filter a specific type of relator
 * 
 * @author Joffrey
 *
 */
public class Relator extends Function {

	public final static String name = "RELATOR";

	public Relator() {
		super(name);
	}

	public Relator(String data) {
		super(name, data);
	}

	/**
	 * Generic method for View's function to filter a specific relator code
	 * (using function's data attribute). This specific function is useful for
	 * Mapping application to focus on a relation function
	 */
	@Override
	public List<Object> evaluateData(Map<Object,LinkedList<String>> data){
		
		List<Object> result = new ArrayList<Object>();
		if(this.getData() != null){
			for (Entry<Object, LinkedList<String>> entry : data
					.entrySet()) {
				String key = (String)entry.getKey();
				LinkedList<String> value = entry.getValue();
				if(this.getOkRelatorCode()){
					result.addAll(value);
				}else{
					
					if(key.equals(MetadataVocabulary.PRIMARY_RESP_RELATOR_CODE.name()) 
							|| key.equals(MetadataVocabulary.ALTERNATIVE_RESP_RELATOR_CODE.name())
							|| key.equals(MetadataVocabulary.SECONDARY_RESP_RELATOR_CODE.name())
							|| key.equals(MetadataVocabulary.CORPORATE_PRIMARY_RESP_RELATOR_CODE.name())
							|| key.equals(MetadataVocabulary.CORPORATE_ALTERNATIVE_RESP_RELATOR_CODE.name())
							|| key.equals(MetadataVocabulary.CORPORATE_SEC_RESP_RELATOR_CODE.name())){
					
						Boolean test = false;
						for (Iterator<String> iterator = value.iterator(); iterator.hasNext();) {
							// basic version
							/*String current = (String) iterator.next();
							String toTest = this.getData();
							if(current.equals(toTest)){
								test = true;
								break;
							}*/
							// TODO version if the relators from rules are different than the relators from the catalog
							RelatorVocabulary currentRelator = RelatorRepository.getByCode(iterator.next());
							RelatorVocabulary relatorToTest = RelatorRepository.getByCode(this.getData());
							if(currentRelator != null && relatorToTest != null && currentRelator.name().equals(relatorToTest.name())){
								test = true;
								break;
							}
						}
						if(test){
							this.setOkRelatorCode(true);
							result.addAll(value);
						
						}
					}
				}
			}
		}
		this.setOkRelatorCode(false);
		return result;
	}
	
	@Override
	public void reset(){
		this.setOkRelatorCode(false);
	}

}
