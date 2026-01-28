package com.senolys.com3t.io.graph;

import java.util.HashMap;
import java.util.Map;

public class GraphEdge {
	
	private String from;
	
	private String to;
	
	private String label;
	
	private Map<String,String> color; 

	public GraphEdge() {
		super();
		color = new HashMap<String,String>();
		color.put("inherit", "to");
	}

	public String getFrom() {
		return from;
	}

	public void setFrom(String from) {
		this.from = from;
	}

	public String getTo() {
		return to;
	}

	public void setTo(String to) {
		this.to = to;
	}

	public String getLabel() {
		return label;
	}

	public void setLabel(String label) {
		this.label = label;
	}

	public Map<String, String> getColor() {
		return color;
	}

	public void setColor(Map<String, String> color) {
		this.color = color;
	}
}
