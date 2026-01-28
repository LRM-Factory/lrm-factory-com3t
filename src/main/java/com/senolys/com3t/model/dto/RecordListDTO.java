package com.senolys.com3t.model.dto;

import java.util.List;

import com.senolys.com3t.input.analysis.model.DocumentRecord;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RecordListDTO {
	
	List<DocumentRecord> records;

}
