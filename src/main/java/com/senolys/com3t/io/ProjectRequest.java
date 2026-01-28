package com.senolys.com3t.io;

import org.springframework.web.multipart.MultipartFile;

public class ProjectRequest {
	
	private String name;
	
	private MultipartFile catalog;
	
	private MultipartFile mappings;

	public ProjectRequest() {
		super();
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public MultipartFile getCatalog() {
		return catalog;
	}

	public void setCatalog(MultipartFile catalog) {
		this.catalog = catalog;
	}

	public MultipartFile getMappings() {
		return mappings;
	}

	public void setMappings(MultipartFile mappings) {
		this.mappings = mappings;
	}
}
