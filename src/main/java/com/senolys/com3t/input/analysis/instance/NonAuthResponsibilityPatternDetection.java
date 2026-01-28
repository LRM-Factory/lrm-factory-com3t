package com.senolys.com3t.input.analysis.instance;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import com.senolys.com3t.input.analysis.core.FieldAggregateData;
import com.senolys.com3t.input.analysis.core.FieldAnalysisComponent;
import com.senolys.com3t.input.analysis.function.view.PersonName;
import com.senolys.com3t.input.analysis.model.Data;
import com.senolys.com3t.input.util.NamePattern;
import com.senolys.com3t.input.view.View;

/**
 * Analyze the fields which contains responsibilities to rank
 * the main detected pattern for representing a responsibility.
 * 
 * @author Joffrey
 *
 */
@SuppressWarnings("serial")
public class NonAuthResponsibilityPatternDetection extends FieldAnalysisComponent{
	
	private final static String SEMANTIC = "RESPONSIBILITY_PATTERN";

	public NonAuthResponsibilityPatternDetection() {
		super(SEMANTIC,5);
	}

	public List<View> evaluate(FieldAggregateData field) {
		
		List<View> result = new ArrayList<View>();
		//LinkedHashMap<String,Integer> frequencies = new LinkedHashMap<String,Integer>();
		LinkedList<NamePattern> patterns = initialization();
		
		for (Iterator<Data> iterator = field.getDatas().iterator(); iterator.hasNext();) {
			Data data = iterator.next();
			String s = stringCleaner(data.getValue());
			
			for (Iterator<NamePattern> iterator2 = patterns.iterator(); iterator2
					.hasNext();) {
				NamePattern p = iterator2.next();
				Pattern pattern = Pattern.compile(p.getPattern());
				Matcher matcher = pattern.matcher(s);
				Boolean found = false;
				while (matcher.find()) {
					found = true;
					p.setFrequency(p.getFrequency()+1);
					//frequencies.put(p, frequencies.get(p)+1);
				}
				if(found){
					break;
				}
			}
		}
		
		Collections.sort(patterns, new NamePatternComparator());

		LinkedList<PersonName> pnfs = new LinkedList<PersonName>();
		for (Iterator<NamePattern> iterator = patterns.iterator(); iterator.hasNext();) {
			NamePattern np = iterator.next();
			if(np.getFrequency() > 0){
				
				// TESTING VERSION
				field.getReport().getPatterns().add(np.getPattern());
								
				// VERSION with VIEWS
				/*PersonName pnf = new PersonName(np.getPattern());
				pnfs.add(pnf);*/
			}
		}
		if(pnfs.size() > 0){

			// VERSION with VIEWS
			/*View v = new View(field.getMetadata());
			for (Iterator<PersonName> iterator = pnfs.iterator(); iterator.hasNext();) {
				PersonName pf = (PersonName) iterator
						.next();
				pf.setIdentifier(v.getMetadata()+pf.getIdentifier());
				v.addFunction(pf);
			}
			result.add(v);*/
		}
		return result;
	}
	
	public class NamePatternComparator implements Comparator<NamePattern> {
	    @Override
	    public int compare(NamePattern np1, NamePattern np2) {
	        return np2.getFrequency().compareTo(np1.getFrequency());
	    }
	}
	
	public LinkedList<NamePattern> initialization(){
		
		LinkedList<NamePattern> patterns = new LinkedList<NamePattern>();

		patterns.add(new NamePattern("[A-Z][\\.]([ ][A-Z][\\.])+([ ][A-Z][a-z]+)","A. B. Scott", 0));  // A. B. Scott
		patterns.add(new NamePattern("[A-Z][a-z]+([ ][a-z]+)([ ][A-Z][a-z]+)", "John de Scott", 0)); // John de Scott
		patterns.add(new NamePattern("[A-Z][\\.]+([ ][A-Z][\\.]+)", "A. B.", 0));  // 
		patterns.add(new NamePattern("[A-Z][a-z]+\\.([ ][A-Z][a-z]+)", "Dr. Scott", 0)); //
		patterns.add(new NamePattern("[A-Z][a-z]+([ ][A-Z][a-z]+\\.)", "Scott Dr.", 0)); // Scott Dr.
		patterns.add(new NamePattern("[A-Z][\\.]+([ ][A-Z][a-z]+)", "A. Scott", 0)); // A. Scott
		patterns.add(new NamePattern("[A-Z][a-z]+([ ][A-Z][\\.]+)", "Scott A.", 0)); // Scott A.
		patterns.add(new NamePattern("[A-Z][a-z]+\\,([ ][A-Z][a-z]+)", "John, Scott", 0)); // John, Scott
		patterns.add(new NamePattern("[A-Z][a-z]+([ ][A-Z][a-z]+)", "John Scott", 0)); //John Scott
		patterns.add(new NamePattern("[A-Z][a-z]+", "John", 0)); // John

		return patterns;
	}
	

	public String stringCleaner(String s) {
		String result = s;
		List<String> regexs = new ArrayList<String>();
		regexs.add("( [a-z]\\p{L}*)+[ ,.]*");

		for (Iterator<String> iterator = regexs.iterator(); iterator.hasNext();) {
			String regex = iterator.next();
			Pattern pattern = Pattern.compile(regex);
			Matcher matcher = pattern.matcher(s);
			while (matcher.find()) {
				for (int i = 0; i <= matcher.groupCount(); i++) {
					result = result.replaceAll(matcher.group(i), "");
				}
			}
		}
		return result;
	}
}
