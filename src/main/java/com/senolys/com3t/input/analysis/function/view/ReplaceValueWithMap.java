package com.senolys.com3t.input.analysis.function.view;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.senolys.com3t.input.analysis.function.Function;
import com.senolys.com3t.input.format.ReplaceMap;

import java.io.IOException;
import java.io.InputStream;
import java.util.*;

import static java.util.Map.entry;

public class ReplaceValueWithMap extends Function {

	public final static String name = "REPLACE_VALUE_WITH_MAP";

	public List<Object> evaluateData(Map<Object, LinkedList<String>> data) {
		ReplaceValueWithMapJSONFile instance = ReplaceValueWithMapJSONFile.getInstance();
		List<Object> result = new ArrayList<Object>();

		for (Map.Entry<Object, LinkedList<String>> entry : data.entrySet()) {
			String metadataName = entry.getKey().toString();
			LinkedList<String> values = entry.getValue();

			Optional<ReplaceMap> found = instance.getReplaceMapOf(metadataName);
			if (found.isPresent()) {
				for (String d : values) {
					String newValue = found.get().getReplacingValue(d);
					result.add(newValue);
				}
			} else {
				result.addAll(values);
			}
		}
		return result;
	}

	@Override
	public void reset() {
		//this.setData("");
	}

	public ReplaceValueWithMap() {
		super(name);
		ReplaceValueWithMapJSONFile.getInstance();
	}

	public ReplaceValueWithMap(String data) {
		super(name, data);
		ReplaceValueWithMapJSONFile.getInstance();
	}



	public static class ReplaceValueWithMapJSONFile {
		private static ReplaceValueWithMapJSONFile instance = null;

		private List<ReplaceMap> replaceMaps;

		private ReplaceValueWithMapJSONFile() {
			InputStream is = getClass().getClassLoader().getResourceAsStream("files/replace_value_with_map.json");
			ObjectMapper mapper = new ObjectMapper();
			try {
				ReplaceMap[] objects = mapper.readValue(is, ReplaceMap[].class);
				this.replaceMaps = Arrays.stream(objects).toList();
			} catch (IOException e) {
				throw new RuntimeException(e);
			}
		}

		public static ReplaceValueWithMapJSONFile getInstance() {
			if (instance == null) {
				instance = new ReplaceValueWithMapJSONFile();
			}
			return instance;
		}

		/**
		 * Obtains the replaceMap object corresponding to the metadata value
		 * @param metadataValue
		 * @return
		 */
		public Optional<ReplaceMap> getReplaceMapOf(String metadataValue) {
			for (ReplaceMap replaceMap : replaceMaps) {
				if (replaceMap.getMetadata().getValue().equals(metadataValue)) {
					return Optional.of(replaceMap);
				}
			}
			return Optional.empty();
		}

	}
}