package com.senolys.com3t.input.analysis;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import java.util.logging.Logger;

import com.senolys.com3t.input.analysis.core.FieldAggregateData;
import com.senolys.com3t.input.analysis.core.RecordAggregateData;
import com.senolys.com3t.input.analysis.model.Analysis;
import com.senolys.com3t.input.analysis.model.RecordBuffer;
import com.senolys.com3t.input.analysis.model.CardinalityVocabulary;
import com.senolys.com3t.input.analysis.model.Datafield;
import com.senolys.com3t.input.analysis.model.DocumentRecord;
import com.senolys.com3t.input.format.Metadata;
import com.senolys.com3t.input.format.MetadataRepository;
import com.senolys.com3t.input.analysis.model.Subfield;

public class MetadataBufferAnalyzer {

	@SuppressWarnings("unused")
	private static final Logger logger = Logger
			.getLogger(MetadataBufferAnalyzer.class.getName());

	/**
	 * Method for metadata analysis inside a single buffer (i.e., a set of
	 * records, for performance purposes). For each record, information about
	 * metadata and fields will be stored and the whole (of records stats) will
	 * be stored in an "analysis" object. Later, each analysis object should be
	 * consolidated with other buffers.
	 * 
	 * @param b
	 *            The list of records to be analyzed
	 * @param model
	 *            the model (i.e., structure) of records
	 * @return
	 */
	public static Analysis process(RecordBuffer b, MetadataRepository marcModel) {
		Analysis analysis = new Analysis();
		List<String> visitedMetadata = new ArrayList<String>();

		for (Iterator<DocumentRecord> iterator = b.getRecords().iterator(); iterator
				.hasNext();) {
			DocumentRecord r = iterator.next();

			// Generate an identifier for the record
			int base = 10000;
			if (r.getControlNumber() != null) {
				r.setId(Long.valueOf(cleanAlphaNum(r.getControlNumber())));
			} else {
				Integer int1 = ThreadLocalRandom.current().nextInt(base,
						base * 100);
				Integer int2 = ThreadLocalRandom.current().nextInt(base,
						base * 100);
				r.setId(Long.valueOf(int1 + int2));
			}

			RecordAggregateData recordAnalysis = new RecordAggregateData(
					String.valueOf(r.getId()));

			// Read each fields of the record
			for (Iterator<Datafield> iterator1 = r.getDatafields().iterator(); iterator1
					.hasNext();) {
				Datafield df = iterator1.next();
				List<Subfield> sfs = df.getSubfields();
				for (Iterator<Subfield> iterator2 = sfs.iterator(); iterator2
						.hasNext();) {

					// Extract metadata of the field
					Subfield s = iterator2.next();
					String key = marcModel.getFieldCode(df.getTag(),
							String.valueOf(s.getCode()));
					
					// Metadata Analysis of the record
					metadataAnalysis(marcModel, key, s.getData(),
							r.getControlNumber(), analysis, visitedMetadata,
							recordAnalysis);
				}
			}

			// Compute results of Metadata Analysis
			Integer resultLevel = recordAnalysis.getRepository().computeResults();
			recordAnalysis.setLevel(resultLevel);
			analysis.getRecords().add(recordAnalysis);
			visitedMetadata.clear();
		}
		//b.getRecords().clear();
		return analysis;
	}
	
	public static String cleanAlphaNum(String dirty) {
		if (dirty != null) {
			char[] charfield = dirty.toCharArray();
			String clean = "";
			for (int i = 0; i < charfield.length; i++) {
                if(Character.isDigit(charfield[i])){
                    clean += charfield[i];
                }
			}
			if(clean.length() > 0){
				return clean;
			}else{
				return dirty;
			}
		} else
			return null;
	}

	private static void metadataAnalysis(MetadataRepository marcModel,
			String key, String data, String controlNumber, Analysis analysis,
			List<String> visitedMetadata, RecordAggregateData recordAnalysis) {
		
		// Store unique key fields
		analysis.addUniqueFieldCount(key);

		Metadata metadata = marcModel.getMetadataFromCode(key);
		
		if (metadata != null) {

			// store information about the field instances
			if (!analysis.getFields().containsKey(key)) {
				analysis.getFields().put(key, new FieldAggregateData(metadata,marcModel));
			}
			analysis.getFields().get(key).addData(data, controlNumber);

			// store information about the metadata
			if (visitedMetadata.contains(metadata.getValue())) {
				// The metadata was already found for this record,
				// let's change the cardinality level
				analysis.getFields().get(key)
						.setCardinality(CardinalityVocabulary.MULTIPLE);
				// the metadata was already evaluated, no need to
				// evaluate it again

			} else {
				// First time we meet this metadata for the current
				// record. Let's analyze the metadata (i.e., call all analyzers assigned to the record)
				recordAnalysis.evaluate(metadata, data);
				visitedMetadata.add(metadata.getValue());
			}
		} else {
			analysis.getUnknownFields().add(key);
		}

	}
}
