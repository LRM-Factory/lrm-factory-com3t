package com.senolys.com3t.functional;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.senolys.com3t.model.dto.IdValueDTO;
import com.senolys.com3t.model.dto.UnmappedMetadataDTO;

import lombok.Data;

@Data
public class RecordSetDataStat {


    private String code;
    private int count;
    private boolean unknown;
    private boolean unmapped;
    private Set<IdValueDTO> examples;

    public RecordSetDataStat(String code, boolean unknown, boolean unmapped) {
        this.code = code;
        this.count = 0;
        this.unknown = unknown;
        this.unmapped = unmapped;
        this.examples = new HashSet<>();
    }

    /**
	 * Add a value with its record ID to the examples list within the limit of 100 examples
	 * @param id
	 * @param value
	 */
	public void addExample(String id, String value) {
		if (examples.size() < 100) {
			examples.add(new IdValueDTO(id, value));
		}
		count++;
	}
}
