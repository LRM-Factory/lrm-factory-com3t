package com.senolys.com3t.service;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.senolys.com3t.model.dto.StatisticDTO;
import com.senolys.com3t.model.dto.StatisticsDTO;
import com.senolys.com3t.model.dto.StatisticName;
import com.senolys.com3t.model.enums.EntityType;
import lombok.Data;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;


@Data
@JsonPropertyOrder
public class DeduplicationStatistics {

	private String projectId;

	private String entityType;

	private int equivalences_count;

	private int resulting_entities_count;


	public DeduplicationStatistics(String projectId, EntityType entityType, Map<String, String> equivalences) {
		this.projectId = projectId;
		this.entityType = entityType.name();
		equivalences_count = equivalences.size();
		resulting_entities_count = new HashSet(equivalences.values()).size();
	}


	public StatisticsDTO toDTO() {
		List<StatisticDTO> dto = new ArrayList<>();

		dto.add(new StatisticDTO(StatisticName.PROJECT, projectId));
		dto.add(new StatisticDTO(StatisticName.DEDUPLICATION_ENTITY_TYPE, entityType));
		dto.add(new StatisticDTO(StatisticName.DEDUPLICATION_EQUIVALENCES_COUNT, String.valueOf(equivalences_count)));
		dto.add(new StatisticDTO(StatisticName.DEDUPLICATION_RESULTING_ENTITIES_COUNT, String.valueOf(resulting_entities_count)));

		return new StatisticsDTO(dto);
	}
}
