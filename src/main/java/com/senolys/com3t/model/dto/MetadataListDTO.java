package com.senolys.com3t.model.dto;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class MetadataListDTO {
	
	private List<MetadataDTO> metadataList;

}
