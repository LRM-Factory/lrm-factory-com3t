package com.senolys.com3t.input.analysis.instance;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.regex.Pattern;

import com.senolys.com3t.input.analysis.core.FieldAggregateData;
import com.senolys.com3t.input.analysis.core.FieldAnalysisComponent;
import com.senolys.com3t.input.analysis.model.Data;
import com.senolys.com3t.input.util.Util;
import com.senolys.com3t.input.util.WordPermutation;
import com.senolys.com3t.input.view.View;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@SuppressWarnings("serial")
public class UnstructuredMetadataAnalyzer extends FieldAnalysisComponent{
    private static final Logger logger = LoggerFactory.getLogger(UnstructuredMetadataAnalyzer.class);

	private final static String SEMANTIC = "UNSTRUCTURED_METADATA";
    private static final Pattern NAME_CLEANER_PATTERN = Pattern.compile("([A-Z]\\p{L}*)+[ ]*");
    private static final Pattern NON_LETTER_PATTERN = Pattern.compile("[^\\p{L} \\.]");
    private static final Pattern MULTIPLE_SPACES_PATTERN = Pattern.compile(" [ ]+");
    private static final Pattern MULTIPLE_DOTS_PATTERN = Pattern.compile("\\.[\\.]+");
    private static final Pattern SPACE_DOT_SPACE_PATTERN = Pattern.compile(" \\. ");
    private static final Pattern SPACE_DOT_END_PATTERN = Pattern.compile(" \\.$");

	public UnstructuredMetadataAnalyzer() {
		super(SEMANTIC,5);
	}

	@SuppressWarnings({ "unchecked", "removal" })
	@Override
	public List<View> evaluate(FieldAggregateData field) {

        List<View> views = new ArrayList<>();

        logger.info("Analyzing unstructured metadata");
        Map<String, Integer> frequencies = this.analyze(field);
        logger.info("Analyzing unstructured metadata: done {} unique words found", frequencies.size());

        if (frequencies.isEmpty()) {
            return views;
        }

        // Calcul de la moyenne harmonique
        logger.info("Harmonic mean computation");
        double sumHarm = frequencies.values().stream()
                .mapToDouble(freq -> 1.0 / freq)
                .sum();

        double harm = frequencies.size() / sumHarm - 1.0;
        logger.info("Harmonic mean: {}, Harmonic sum: {}", harm, sumHarm);

        // Tri par valeur (fréquence)
        frequencies = Util.sortByValue(frequencies);

        // Filtrage et tri par longueur en une seule passe
        logger.info("Filtered and sorted words");
        List<String> validKeys = frequencies.entrySet().stream()
                .filter(entry -> entry.getValue() > harm)
                .map(Entry::getKey)
                .sorted((s1, s2) -> Integer.compare(s2.length(), s1.length()))
                .toList();
        logger.info("Filtered and sorted words: done");

        // Regroupement optimisé
        logger.info("Grouping words");
        Map<String, List<String>> groupedKeys = new HashMap<>();
        for (String key : validKeys) {
            if (key.length() <= 2) continue;

            boolean found = false;
            for (String existingKey : groupedKeys.keySet()) {
                if (existingKey.contains(key)) {
                    groupedKeys.get(existingKey).add(key);
                    found = true;
                    break;
                }
            }

            if (!found) {
                groupedKeys.put(key, new ArrayList<>());
            }
        }
        logger.info("Grouping words: done");

        // Affichage des résultats

        // Ajout au rapport
        logger.info("Add to the report: {} unique words found", groupedKeys.size());
        groupedKeys.keySet().stream()
                .filter(field::exists)
                .forEach(key -> field.getReport().getFreemeta().add(key));

        return views;

	}
    public Map<String, Integer> analyze(FieldAggregateData field) {
        Map<String, Integer> frequencies = new HashMap<String, Integer>();
        WordPermutation perm = new WordPermutation(1,4);

        for (Data data : field.getDatas()) {
            String d = nameCleaner(data.getValue());
            perm.process(d);

            for (String comb : perm.getPermutations()) {
                frequencies.merge(comb, 1, Integer::sum);
            }
        }
        return frequencies;
    }

    public String nameCleaner(String s) {
        if (s == null || s.isEmpty()) {
            return s;
        }

        String result = NAME_CLEANER_PATTERN.matcher(s).replaceAll("");
        result = NON_LETTER_PATTERN.matcher(result).replaceAll("");
        result = MULTIPLE_SPACES_PATTERN.matcher(result).replaceAll(" ");
        result = MULTIPLE_DOTS_PATTERN.matcher(result).replaceAll(".");
        result = SPACE_DOT_SPACE_PATTERN.matcher(result).replaceAll(" ");
        result = SPACE_DOT_END_PATTERN.matcher(result).replaceAll("");

        return result.trim();
    }
}
