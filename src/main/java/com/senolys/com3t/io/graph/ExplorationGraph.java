package com.senolys.com3t.io.graph;

import java.util.ArrayList;
import java.util.List;

public class ExplorationGraph {
	
	private List<GraphNode> nodes;
	
	private List<GraphEdge> edges;

	public ExplorationGraph() {
		super();
		nodes = new ArrayList<GraphNode>();
		edges = new ArrayList<GraphEdge>();
	}

	public List<GraphNode> getNodes() {
		return nodes;
	}

	public void setNodes(List<GraphNode> nodes) {
		this.nodes = nodes;
	}

	public List<GraphEdge> getEdges() {
		return edges;
	}

	public void setEdges(List<GraphEdge> edges) {
		this.edges = edges;
	}
}
