package com.senolys.com3t.model.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.senolys.com3t.migration.model.out.ModelObject;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonPropertyOrder(alphabetic = true)
public class BatchStatistics {
	private int records_count;
	private long duration;
	private int created_entities;
	private int created_entities_before_deduplication;
	@JsonIgnore
	private Set<String> used_cases;
	private int fast_deduplicated_entities;
	private double avg_cases_count_per_record;

	@JsonProperty("examples")
	private List<ModelCaseRecordExampleDTO> examplesDTO = new ArrayList<>();

	@JsonIgnore
	private Map<String, List<String>> examples = new HashMap<>();

	public BatchStatistics(
			int records_count,
			int created_entities,
			Set<String> used_cases,
			int fast_deduplicated_entities,
			int casesCount,
			int created_entities_before_deduplication,
			long duration,
			Map<String, List<String>> examples)
	{
		this.records_count = records_count;
		this.duration = duration;
		this.created_entities = created_entities;
		this.created_entities_before_deduplication = created_entities_before_deduplication;
		this.used_cases = used_cases;
		this.fast_deduplicated_entities = fast_deduplicated_entities;
		this.avg_cases_count_per_record = (double) casesCount / records_count;
		this.examples = examples;
		examples.forEach((k, v) -> examplesDTO.add(new ModelCaseRecordExampleDTO(k, v)));
	}


	@Setter
	public static class Builder {

		private final long startTime;
		private int casesCount;
		private int records_count;
		private int created_entities;

		private Set<String> used_cases;
		private int fast_deduplicated_entities;
		private int created_entities_before_deduplication = 0;
		private Map<String, List<String>> examples;

		public Builder() {
			startTime = System.currentTimeMillis();
			examples = new HashMap<>();
		}

		public void setRecords_count(int records_count) {
			this.records_count = records_count;
		}

		public void setCreated_entities(int created_entities) {
			this.created_entities = created_entities;
		}

		public void setFast_deduplicated_entities(int fast_deduplicated_entities) {
			this.fast_deduplicated_entities = fast_deduplicated_entities;
		}

		public void setCasesCount(int casesCount) {
			this.casesCount = casesCount;
		}

		/**
		 * Try to add a case to the examples (does nothing if MAX_EXAMPLES limit has been reached for the Model Case
		 *
		 * @param caseId   The identifier of the model case
		 * @param work MigrationEntity of type WORK
		 */
		public void tryAddExample(String caseId, ModelObject work) {
			// add to example, given that we don't already have 10 examples
			if (!examples.containsKey(caseId)) {
				examples.put(caseId, new ArrayList<>());
			}
			if (examples.get(caseId).size() < 10) {
				examples.get(caseId).add(work.getIdentifier());
			}
		}

		/**
		 * Builder function
		 * @return BatchStatistics obj
		 */
		public BatchStatistics build() {
			long duration = System.currentTimeMillis() - startTime;
			return new BatchStatistics(
					records_count,
					created_entities,
					used_cases,
					fast_deduplicated_entities,
					casesCount,
					created_entities_before_deduplication,
					duration,
					examples);
		}

		public void setCreated_entities_before_deduplication(Integer count) {
			created_entities_before_deduplication = count;
		}

		/**
		 * Functions that search for an example with an identifier that matches `identifier` and replace its value by
		 * the `newID` if found.
		 * This function is called during the fast deduplication when identifier are updated to be more "clean"
		 *
		 * @param oldId the old identifier (mostly random)
		 * @param newID the old identifier (ususally more meaningfull)
		 */
		public void updateExamplesWithNewId(String oldId, String newID) {
			Set<String> keys = new HashSet<>(examples.keySet());
			for (String key: keys) {
				List<String> values = new ArrayList<>(examples.get(key));
				List<String> newValues = new ArrayList<>();
				for(String id: values){
					if(id.equals(oldId)){
						newValues.add(newID);
					}else{
						newValues.add(id);
					}
				}
				examples.put(key, newValues);
			}
		}
	}
}
