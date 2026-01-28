package com.senolys.com3t.model.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@Data
@NoArgsConstructor
public class StatisticDTO {
	private String title;
	private String description;
	private String value;
	private String type;
	private Integer batchNumber;

	public StatisticDTO(StatisticName statistic, String value){
		this.title = statistic.getTitle();
		this.description = statistic.getDescription();
		this.type = statistic.getType();
		this.value = value;
	}

	public StatisticDTO(StatisticName statistic, String value, int batchNumber){
		this(statistic, value);
		this.batchNumber = batchNumber;
	}


}
