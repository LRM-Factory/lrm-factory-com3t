package com.senolys.com3t.model.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class MetadataDTO {
	
	private String metagroup;
	
	private String value;
	
	private String code;
	
	private Boolean multiple;

}
