package com.senolys.com3t.migration;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;

import org.springframework.stereotype.Component;

import com.senolys.com3t.migration.model.Version;
import com.senolys.com3t.migration.model.v4.ModelVersionV4;

@Component(value = "system")
public class ModelRepository {
	
	private List<Version> models;

	public ModelRepository() {
		this.setModels(List.of(new ModelVersionV4()));
	}
	
	public Version getVersion(String version){
		for (Iterator<Version> iterator = models.iterator(); iterator.hasNext();) {
			Version v = iterator.next();
			if(v.getVersion().equals(version)){
				return v;
			}
		}
		return null;
	}
	
	public List<String> getAllVersions(){
		List<String> vs = new ArrayList<String>();
		for (Iterator<Version> iterator = models.iterator(); iterator.hasNext();) {
			Version v = iterator.next();
			vs.add(v.getVersion());
		}
		return vs;
	}

	public List<Version> getModels() {
		return models;
	}

	public void setModels(List<Version> models) {
		this.models = models;
	}
}
