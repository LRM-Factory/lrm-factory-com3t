package com.senolys.com3t.input.analysis.function.view;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import com.senolys.com3t.input.analysis.function.Function;
import com.senolys.com3t.input.format.MetadataVocabulary;

public class PersonName extends Function {

	public final static String name = "PERSONNAME";

	private String firstName = "";

	private String lastName = "";

	private String fullName = "[unknown]";

	public PersonName() {
		super(name);
	}

	public PersonName(String data) {
		super(name, data);
	}

	public List<Object> evaluateData(Map<Object, LinkedList<String>> data) {

		List<Object> result = new ArrayList<Object>();

		for (Entry<Object, LinkedList<String>> entry : data.entrySet()) {
			String key = (String) entry.getKey();
			LinkedList<String> value = entry.getValue();
			if(value != null && value.size() > 0){
				
				if (!firstName.equals("") && !lastName.equals("")) {
					
					updateFullName();
					result.clear();
					result.add(fullName);
					firstName = "";
					lastName = "";
				} else {
	
					// update firstname or lastname
					if (lastName.equals("") && key.equals(MetadataVocabulary.PRIMARY_RESP_NAME.name())
							|| key.equals(MetadataVocabulary.ALTERNATIVE_RESP_NAME
									.name())
							|| key.equals(MetadataVocabulary.SECONDARY_RESP_NAME
									.name())) {
						for (Iterator<String> iterator = value.iterator(); iterator
								.hasNext();) {
							String s = iterator.next();
								lastName = s;
								updateFullName();
								result.clear();
								result.add(fullName);
								break;
						}
					}
	
					else if (firstName.equals("") && key
							.equals(MetadataVocabulary.PRIMARY_RESP_NAME_OTHER_PART
									.name())
							|| key.equals(MetadataVocabulary.ALTERNATIVE_RESP_NAME_OTHER_PART
									.name())
							|| key.equals(MetadataVocabulary.SECONDARY_RESP_NAME_OTHER_PART
									.name())) {
						for (Iterator<String> iterator = value.iterator(); iterator
								.hasNext();) {
							String s = iterator.next();
								firstName = s;
								updateFullName();
								result.clear();
								result.add(fullName);
								break;
	
						}
					}
	
					
	
				}
			}
		}

		return result;
	}

	private void updateFullName() {
		if(!firstName.isEmpty() && !firstName.equals(" ") && !lastName.isEmpty() && !lastName.equals(" ")){
			fullName = firstName + " " + lastName;
		}else if(!firstName.isEmpty() && !firstName.equals(" ") && !fullName.contains(firstName)){
				fullName = firstName;
		}else if(!lastName.isEmpty() && !lastName.equals(" ") && !fullName.contains(lastName)){
				fullName = lastName;
		}
		
		/*if(fullName != null){
			fullName = fullName.replaceAll("\\s+", " ");
		}*/
	}

	@Override
	public void reset() {
		firstName = "";
		lastName = "";
		fullName = "[unknown]";
	}

	@Override
	public String toString() {
		return "Person Name " + getData();
	}

	public String getFirstName() {
		return firstName;
	}

	public void setFirstName(String firstName) {
		this.firstName = firstName;
	}

	public String getLastName() {
		return lastName;
	}

	public void setLastName(String lastName) {
		this.lastName = lastName;
	}

}
