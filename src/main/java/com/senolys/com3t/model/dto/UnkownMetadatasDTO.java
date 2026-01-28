package com.senolys.com3t.model.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UnkownMetadatasDTO {
	private int count;
	private List<UnkownMetadataDTO> unknown;

	public UnkownMetadatasDTO(List<UnkownMetadataDTO> unmapped) {
		this.unknown = unmapped;
		this.count = unmapped.size();
	}
}
