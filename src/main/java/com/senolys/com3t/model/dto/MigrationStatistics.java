package com.senolys.com3t.model.dto;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.google.common.base.Joiner;
import com.senolys.com3t.input.format.Metadata;
import com.senolys.com3t.input.view.View;
import com.senolys.com3t.migration.model.Mapping;
import com.senolys.com3t.migration.model.ModelCase;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.commons.lang3.time.DurationFormatUtils;

import java.util.*;
import java.util.stream.Collectors;

@Data
@NoArgsConstructor
@JsonPropertyOrder(alphabetic = true)
public class MigrationStatistics {

	//private long id;
	//private int migration_number;
	private String project;
	private long duration;
	//AVANT MIGRATION
	private long records_count;
	private int patterns_count;
	private int mappings_count;
	// ANALYSE MIGRATION
	private int undetected_patterns_count;
	private double used_metadata_percent;
	// RESULTAT MIGRATION
	private int batch_size;
	private int batch_count;
	private long created_entities;
	private long created_entities_before_fast_deduplication;
	private long avg_batch_time;
	private double avg_entities_created_by_record;
	private double avg_rules_avoided_by_record;
	//per batch info
	private List<BatchStatistics> batches;
	// DEDUPLICATION LEGERE
	private int skipped_deduplication_entities;
	// DEDUPLICATION LOURDE
	//private int deduplicated_entities;//TODO: not yet populated
	//private int not_deduplicated_entities;//TODO: not yet populated
	//private double avoided_deduplication;//TODO: not yet populated

	//Après chaque sprint
	// private long duration; //TODO: not yet populated
	// private double XX; //TODO: not yet populated
	// private Pair<Integer, Double> avg_avoided_rules_per_migration;//TODO: not yet populated
	// private Pair<Integer, Integer> batches_per_migration;//TODO: not yet populated

	private Map<String, List<String>> examples;


	/**
	 * @param project                           the project name
	 * @param duration                          the duration in seconds
	 * @param records_count                     number of records in the migration
	 * @param patterns_count
	 * @param mappings_count
	 * @param undetected_patterns_count
	 * @param usedMetadataPercent
	 * @param batchSize
	 * @param batchCount
	 * @param avg_entities_created_by_record
	 * @param average_avoided_cases_per_records
	 * @param batches
	 * @param reducedExamples
	 */
	private MigrationStatistics(
			String project,
			long duration,
			long records_count,
			int patterns_count,
			int mappings_count,
			int undetected_patterns_count,
			double usedMetadataPercent,
			int batchSize,
			int batchCount,
			long created_entities,
			long created_entities_before_fast_deduplication,
			long avg_batch_time,
			double avg_entities_created_by_record,
			int fast_deduplication_deduplicated_entities,
			double average_avoided_cases_per_records,
			List<BatchStatistics> batches,
			Map<String, List<String>> reducedExamples) {
		this.project = project;
		this.duration = duration;
		this.records_count = records_count;
		this.patterns_count = patterns_count;
		this.mappings_count = mappings_count;
		this.undetected_patterns_count = undetected_patterns_count;
		this.used_metadata_percent = usedMetadataPercent;
		this.batch_size = batchSize;
		this.batch_count = batchCount;
		this.created_entities = created_entities;
		this.created_entities_before_fast_deduplication = created_entities_before_fast_deduplication;
		this.avg_batch_time = avg_batch_time;
		this.avg_entities_created_by_record = avg_entities_created_by_record;
		this.skipped_deduplication_entities = fast_deduplication_deduplicated_entities;
		this.avg_rules_avoided_by_record = average_avoided_cases_per_records;
		this.batches = batches;
		this.examples = reducedExamples;
	}

	public List<ExampleDTO> getExamplesDTO(){
		List<ExampleDTO> list = new ArrayList<>();
		// add examples
		examples.forEach((k, v) -> {
			String title = String.format("Examples of ModelCase: %s", k);
			String description = String.format("Ids of records which passed the ModelCase: %s", k);
			String value = Joiner.on(", ").join(v);
			list.add(new ExampleDTO(title, description, v));
		});
		return list;
	}

	public StatisticsDTO toDTO() {
		List<StatisticDTO> list = new ArrayList<>();
		list.add(new StatisticDTO(StatisticName.PROJECT, project));
		list.add(new StatisticDTO(StatisticName.DURATION, DurationFormatUtils.formatDurationHMS(duration)));
		list.add(new StatisticDTO(StatisticName.RECORDS_COUNT, String.valueOf(records_count)));
		list.add(new StatisticDTO(StatisticName.PATTERNS_COUNT, String.valueOf(patterns_count)));
		list.add(new StatisticDTO(StatisticName.MAPPINGS_COUNT, String.valueOf(mappings_count)));
		list.add(new StatisticDTO(StatisticName.UNDETECTED_PATTERNS_COUNT, String.valueOf(undetected_patterns_count)));
		list.add(new StatisticDTO(StatisticName.USED_METADATA_PERCENT, String.valueOf(used_metadata_percent)));
		list.add(new StatisticDTO(StatisticName.BATCH_SIZE, String.valueOf(batch_size)));
		list.add(new StatisticDTO(StatisticName.BATCH_COUNT, String.valueOf(batch_count)));
		list.add(new StatisticDTO(StatisticName.CREATED_ENTITIES, String.valueOf(created_entities)));
		list.add(new StatisticDTO(StatisticName.AVG_BATCH_TIME, DurationFormatUtils.formatDurationHMS(avg_batch_time)));
		list.add(new StatisticDTO(StatisticName.AVG_ENTITIES_CREATED_BY_RECORD, String.valueOf(avg_entities_created_by_record)));
		list.add(new StatisticDTO(StatisticName.SKIPPED_DEDUPLICATION_ENTITIES, String.valueOf(skipped_deduplication_entities)));
		list.add(new StatisticDTO(StatisticName.AVG_RULES_AVOIDED_BY_RECORD, String.valueOf(avg_rules_avoided_by_record)));
		list.add(new StatisticDTO(StatisticName.CREATED_ENTITIES_BEFORE_FAST_DEDUPLICATION, String.valueOf(created_entities_before_fast_deduplication)));

		//foreach batch
		for (int i = 0; i < batches.size(); i++) {
			BatchStatistics batch = batches.get(i);
			list.add(new StatisticDTO(StatisticName.DURATION_BATCH, DurationFormatUtils.formatDurationHMS(batch.getDuration()), i));
			list.add(new StatisticDTO(StatisticName.CREATED_ENTITIES_BATCH, String.valueOf(batch.getCreated_entities()), i));
			list.add(new StatisticDTO(StatisticName.RECORDS_COUNT_BATCH, String.valueOf(batch.getRecords_count()), i));
			list.add(new StatisticDTO(StatisticName.SKIPPED_DEDUPLICATION_ENTITIES_BATCH, String.valueOf(batch.getFast_deduplicated_entities()), i));
			list.add(new StatisticDTO(StatisticName.RULES_AVOIDED_BATCH, String.valueOf(patterns_count - batch.getUsed_cases().size()), i));
			list.add(new StatisticDTO(StatisticName.AVG_PATTERNS_PER_RECORD, String.valueOf(batch.getAvg_cases_count_per_record()), i));
			list.add(new StatisticDTO(StatisticName.CREATED_ENTITIES_BEFORE_FAST_DEDUPLICATION_BATCH, String.valueOf(batch.getCreated_entities_before_deduplication()), i));
		}

		return new StatisticsDTO(list);
	}

	public static class Builder {
		private final String project;
		private final long created_at;
		private final int batchSize;
		private int batchCount;
		private final long total_records_number;
		private int total_patterns_count;
		private int total_mappings_count;
		private List<ModelCase> patterns = new ArrayList<>();
		private Set<String> usedCases = new HashSet<>();
		private List<Metadata> metadataList = new ArrayList<>();
		private int used_metadata;
		private double rdafr_compliance;//TODO: not yet populated
		private double average_avoided_cases_per_records;
		private final List<BatchStatistics> batches = new ArrayList<>();

		private long created_entities_before_fast_deduplication;

		private Map<String, List<String>> examples = new HashMap<>();

		public Builder(String project,
					   long recordsNumber,
					   List<Metadata> metadata,
					   List<ModelCase> cases,
					   int batchSize) {
			this.project = project;
			this.created_at = System.currentTimeMillis();
			this.total_records_number = recordsNumber;
			this.metadataList = metadata;
			this.patterns = cases;
			this.batchSize = batchSize;
			this.created_entities_before_fast_deduplication = 0;
			init();
		}

		private void init() {
			total_patterns_count = patterns.size();
			total_mappings_count = patterns.stream()
					.flatMap(md -> md.getMappings().stream())
					.toList()
					.size();
			Set<View> views = patterns.stream().flatMap(it -> it.getMappings().stream()
					.map(Mapping::getView))
					.collect(Collectors.toSet());
			used_metadata = views.size();
			this.batchCount = (int) Math.ceil((double) total_records_number / batchSize);
		}

		public void addBatchStatistics(BatchStatistics batchStatistics) {
			batches.add(batchStatistics);
			usedCases.addAll(batchStatistics.getUsed_cases());
			created_entities_before_fast_deduplication += batchStatistics.getCreated_entities_before_deduplication();
			batchStatistics.getExamples().forEach(this::mergeExamples);
		}

		public void mergeExamples(String modelCaseIdentifier, List<String> recordIds) {
			if (!examples.containsKey(modelCaseIdentifier)) {
				examples.put(modelCaseIdentifier, recordIds);
			} else {
				examples.get(modelCaseIdentifier).addAll(recordIds);
			}
		}

		public MigrationStatistics build() {
			long duration = System.currentTimeMillis() - created_at;
			double usedMetadataPercent = (double) (used_metadata * 100) / metadataList.size();
			long avg_batch_time = Double.valueOf(batches.stream()
					.mapToLong(BatchStatistics::getDuration)
					.average()
					.orElse(0.0))
					.longValue();
			long created_entities = batches.stream()
					.mapToLong(BatchStatistics::getCreated_entities)
					.sum();
			long created_entities_before_fast_deduplication = batches.stream()
					.mapToLong(BatchStatistics::getCreated_entities_before_deduplication)
					.sum();
			double avg_entities_created_by_record = (double) created_entities / total_records_number;
			int fast_deduplication_deduplicated_entities = batches.stream()
					.mapToInt(BatchStatistics::getFast_deduplicated_entities)
					.sum();
			double average_avoided_cases_per_records = total_patterns_count - batches.stream()
					.mapToDouble(it ->
							(it.getAvg_cases_count_per_record() * it.getRecords_count()) / total_records_number)
					.sum();

			int undetected_patterns_count = total_patterns_count - usedCases.size();

			Map<String, List<String>> reducedExamples = new HashMap<>();
			examples.forEach((k, v) -> {
				List<String> shuffled = new ArrayList<>(v);
				Collections.shuffle(shuffled);
				int n = Math.min(shuffled.size(), 10);
				List<String> tmp = new ArrayList<>();
				for (int i = 0; i < n; i++) {
					tmp.add(shuffled.get(i));
				}
				reducedExamples.put(k, tmp);
			});


			return new MigrationStatistics(
					project, duration, total_records_number, total_patterns_count, total_mappings_count,
					undetected_patterns_count, usedMetadataPercent, batchSize, batchCount, created_entities,
					created_entities_before_fast_deduplication,
					avg_batch_time, avg_entities_created_by_record, fast_deduplication_deduplicated_entities,
					average_avoided_cases_per_records, batches, reducedExamples);
		}
	}
}
