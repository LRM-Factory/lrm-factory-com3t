package com.senolys.com3t.input;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import com.senolys.com3t.input.analysis.model.Datafield;
import com.senolys.com3t.input.analysis.model.DocumentRecord;
import com.senolys.com3t.input.analysis.model.RecordBuffer;
import com.senolys.com3t.input.analysis.model.Subfield;
import com.senolys.com3t.input.format.MetaGroup;
import com.senolys.com3t.input.format.Metadata;
import com.senolys.com3t.input.format.MetadataRepository;
import com.senolys.com3t.input.specific.SpecificMetadata;
import com.senolys.com3t.input.specific.SpecificMetadataImpl;
import com.senolys.com3t.input.util.MARCUtils;

public class CatalogReader {

	public List<List<MetaGroup>> getBufferData(RecordBuffer b, MetadataRepository mRepo, MARCUtils utils) {

		List<List<MetaGroup>> data = new ArrayList<>();
		Integer i; // counter/index of metagroup
		Integer di; // counter/index of datafield

		for (DocumentRecord r : b.getRecords()) {
			
			r = utils.cleanRecord(r);

			SpecificMetadata specMeta = new SpecificMetadataImpl();
			List<MetaGroup> recordData = new ArrayList<>();
			Map<String, MetaGroup> groups = new HashMap<>();

			di = 0;
			i = 0;

			// Read each fields of the record
			for (Datafield df : r.getDatafields()) {
				List<Subfield> sfs = df.getSubfields();

				// MetaGroup group = new MetaGroup(i);

				for (Subfield subfield : sfs) {

					// Extract metadata of the field
					Subfield s = subfield;
					String key = mRepo.getFieldCode(df.getTag(), String.valueOf(s.getCode()));
					Metadata metadata = mRepo.getMetadataFromCode(key);

					if (metadata != null) {

						// Get the correct metagroup
						MetaGroup group = null;
						if (!groups.containsKey(metadata.getMetaGroup() + di + i)) {
							group = new MetaGroup(i);
							i++;
							groups.put(metadata.getMetaGroup() + di + i, group);
						} else {
							group = groups.get(metadata.getMetaGroup() + di + i);
						}

						// Assign data
						if (!group.getData().containsKey(metadata)) {
							group.getData().put(metadata, new LinkedList<String>());
						}
						group.getData().get(metadata).add(s.getData());
					} else {
						// System.out.println("Metadata is null for "+key);
					}
				}

				di++;
			}

			/**
			 * Evaluate each MetaGroup of the record in case of specific treatments
			 */
			for (Entry<String, MetaGroup> entry : groups.entrySet()) {
				MetaGroup mg = entry.getValue();

				specMeta.evaluate(mg, mRepo);
			}

			recordData.addAll(groups.values());
			recordData.addAll(specMeta.getExtendedMG());

			data.add(recordData);
		}
		return data;
	}

}
