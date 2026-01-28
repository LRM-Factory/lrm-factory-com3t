package com.senolys.com3t.model.dto;

public enum StatisticName {

	PROJECT("project", "The name of the project", "info"),
	RECORDS_COUNT("records_count", "Number of records processed", "info"),
	PATTERNS_COUNT("model_cases_count", "Number of model cases found in the rules file", "info"),
	MAPPINGS_COUNT("mappings_count", "Number of mappings found in the rules file", "info"),
	UNDETECTED_PATTERNS_COUNT("undetected_patterns_count", "Number of patterns not found in records", "info"),
	USED_METADATA_PERCENT("used_metadata_percent", "Percentage of metadata used in mappings out of those declared in incoming file", "info"),
	BATCH_SIZE("batch_size", "Max number of records processed at once in each batch", "info"),
	BATCH_COUNT("batch_count", "Number of batches", "info"),
	CREATED_ENTITIES("created_entities", "Number of created entities", "info"),
	AVG_BATCH_TIME("avg_batch_time", "Average processing time of each batch (in seconds)", "info"),
	AVG_ENTITIES_CREATED_BY_RECORD("avg_entities_created_by_record", "Average number of entities created per record", "info"),
	SKIPPED_DEDUPLICATION_ENTITIES("skipped_deduplication_entities", "Number of entities that weren't created due to the fast deduplication process", "info"),
	AVG_RULES_AVOIDED_BY_RECORD("avg_rules_avoided_by_record", "Average number of rules avoided by record", "info"),
	DURATION("duration", "Duration of the migration", "info"),
	RECORDS_COUNT_BATCH("records_count_batch", "Number of records", "info"),
	DURATION_BATCH("duration_batch", "Duration of the batch", "info"),
	CREATED_ENTITIES_BATCH("created_entities_batch", "Number of created entities for this batch", "info"),
	RULES_AVOIDED_BATCH("rules_avoided_batch", "Number of rules avoided for this batch", "info"),
	SKIPPED_DEDUPLICATION_ENTITIES_BATCH("skipped_deduplication_entities_batch", "Number of entities that weren't created due to the fast deduplication process for this batch", "info"),
	AVG_PATTERNS_PER_RECORD("avg_patterns_per_record", "Average number of patterns activated by record for this batch", "info"),
	CREATED_ENTITIES_BEFORE_FAST_DEDUPLICATION("created_entities_before_fast_deduplication", "Number of created entities before the fast deduplication was applied", "info"),
	CREATED_ENTITIES_BEFORE_FAST_DEDUPLICATION_BATCH("created_entities_before_fast_deduplication_batch", "Number of created entities of the batch before the fast deduplication was applied", "info"),
	DEDUPLICATION_ENTITY_TYPE("deduplication_entity_type", "The type of entities that were deduplicated", "info"),
	DEDUPLICATION_EQUIVALENCES_COUNT("equivalences_count", "The number of equivalences found (i.e. the number of entities to be merged)", "info"),
	DEDUPLICATION_RESULTING_ENTITIES_COUNT("resulting_entities_count","The number of entities after merging them" , "info");

	private final String title;
	private final String description;
	private final String type;

	StatisticName(String title, String description, String type) {
		this.title = title;
		this.description = description;
		this.type = type;
	}

	public String getTitle() {
		return title;
	}

	public String getDescription() {
		return description;
	}

	public String getType() {
		return type;
	}
}
