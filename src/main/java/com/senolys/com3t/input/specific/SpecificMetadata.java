package com.senolys.com3t.input.specific;

import java.util.List;

import com.senolys.com3t.input.format.MetaGroup;
import com.senolys.com3t.input.format.MetadataRepository;

public interface SpecificMetadata {
	
	void evaluate(MetaGroup m, MetadataRepository mRepo);
	
	List<MetaGroup> getExtendedMG();

}
