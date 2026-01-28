package com.senolys.com3t.io.graph;

public class GraphNode {
	
	private String id;
	
	private String label;
	
	private String title;
	
	private String color;

	public GraphNode() {
		super();
	}

	public GraphNode(String id, String label, String title, String color) {
		super();
		this.id = id;
		this.label = label;
		this.title = title;
		this.color = color;
	}

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getLabel() {
		return label;
	}

	public void setLabel(String label) {
		this.label = label;
	}

	public String getTitle() {
		return title;
	}

	public void setTitle(String title) {
		this.title = title;
	}

	public String getColor() {
		return color;
	}

	public void setColor(String color) {
		this.color = color;
	}
}
