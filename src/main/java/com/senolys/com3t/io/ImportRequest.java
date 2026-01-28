package com.senolys.com3t.io;

public class ImportRequest {
	
	private String filename;
	
	private String format;

	public ImportRequest() {
	}

	public String getFilename() {
		return filename;
	}

	public void setFilename(String filename) {
		this.filename = filename;
	}

	public String getFormat() {
		return format;
	}

	public void setFormat(String format) {
		this.format = format;
	}
}
