package com.senolys.com3t.input;

import java.util.List;
import java.util.Map;

import com.senolys.com3t.input.analysis.InstanceAnalyzer;
import com.senolys.com3t.input.analysis.MetadataAnalyzer;
import com.senolys.com3t.input.analysis.model.Analysis;
import com.senolys.com3t.input.analysis.model.RecordBuffer;
import com.senolys.com3t.input.format.MetadataRepository;
import com.senolys.com3t.input.view.View;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RecordCatalog implements Catalog {

	private String id;
	private Analysis analysis;
	private MetadataRepository metadataRepository;
	private List<RecordBuffer> buffers;
	
	@Override
	public void analyzeMetadata() {
		final MetadataAnalyzer analyzer = new MetadataAnalyzer();
		analysis = analyzer.exec(buffers, metadataRepository);
	}
	
	@Override
	public Map<String,View> analyzeInstance() {
		final InstanceAnalyzer analyzer = new InstanceAnalyzer();
		return analyzer.exec(analysis);
	}
	

}
