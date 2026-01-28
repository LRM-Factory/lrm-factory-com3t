package com.senolys.com3t.input;

import java.util.List;
import java.util.Map;

import org.springframework.data.jpa.repository.query.Meta;

import com.senolys.com3t.input.analysis.model.Analysis;
import com.senolys.com3t.input.analysis.model.RecordBuffer;
import com.senolys.com3t.input.format.Metadata;
import com.senolys.com3t.input.format.MetadataRepository;
import com.senolys.com3t.input.view.View;

public interface Catalog {
	
	void analyzeMetadata();
	
	Map<String,View> analyzeInstance();
	
	Analysis getAnalysis();
	
	List<RecordBuffer> getBuffers();

	MetadataRepository getMetadataRepository();

}
