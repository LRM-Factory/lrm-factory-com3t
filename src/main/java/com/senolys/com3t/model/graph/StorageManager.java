package com.senolys.com3t.model.graph;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.tinkerpop.blueprints.Direction;
import com.tinkerpop.blueprints.Edge;
import com.tinkerpop.blueprints.Element;
import com.tinkerpop.blueprints.Graph;
import com.tinkerpop.blueprints.Vertex;
import com.tinkerpop.blueprints.impls.tg.TinkerGraph;

public class StorageManager {

	public final static String NODE = "Vertex";
	public final static String EDGE = "Edge";

	private String name;
	private Graph graph = new TinkerGraph();

	private Set<String> nodeTypes = new HashSet<String>();
	private Set<String> relationTypes = new HashSet<String>();

	public StorageManager(String name) {
		super();
		this.name = name;
	}

	public Boolean createtNodeIfNotExist(String type, String id) {
		Vertex node = this.getNode(id, type);

		if (node == null) {
			Vertex v = graph.addVertex(id);
			v.setProperty("identifier", id);
			v.setProperty("class", type);
			return true;
		} else {
			return false;
		}
	}

	public Boolean createEdgeIfNotExist(String typeOUT, String idOUT, String typeIN, String idIN, String relation,
			Integer index) {

		// check if relation not already exists
		Vertex parent = this.getNode(idOUT, typeOUT);
		Vertex child = this.getNode(idIN, typeIN);
		boolean found = false;
		if (parent != null && child != null) {
			for (String c : getChilds(typeOUT, idOUT, relation)) {
				if (c.equals(idIN)) {
					found = true;
					break;
				}
			}
			if (!found) {
				Edge e = graph.addEdge(null, parent, child, relation);
				e.setProperty("index", index);
				return true;
			} else {
				return false;
			}

		} else {
			System.out.println("Impossible to make the relationship " + relation);
			System.out.println("Vertex parent " + parent);
			System.out.println("Vertex child " + child);
			System.out.println("IdOUT " + idOUT);
			System.out.println("IdOUT " + idIN);
			return false;
		}
	}

	public void removeEdge(String typeOUT, String idOUT, String typeIN, String idIN, String relation) {
		Vertex parent = this.getNode(idOUT, typeOUT);
		Vertex child = this.getNode(idIN, typeIN);
		Edge toRemove = null;
		for (Iterator<Edge> iterator = graph.getEdges().iterator(); iterator.hasNext();) {
			Edge e = iterator.next();
			if (e.getVertex(Direction.OUT).getId().equals(parent.getId())) {
				if (e.getVertex(Direction.IN).getId().equals(child.getId())) {
					toRemove = e;
					break;
				}
			}
		}

		if (toRemove != null) {
			graph.removeEdge(toRemove);
		}
	}

	public void addProperty(String type, String id, String key, String value) {
		Vertex v = this.getNode(id, type);
		v.setProperty(key, value);
	}

	public Vertex getNode(String identifier) {
		for (Vertex v : graph.getVertices("identifier", identifier)) {
			return v;
		}
		return null;
	}

	public Vertex getNode(String identifier, String type) {
		for (Vertex v : graph.getVertices("identifier", identifier)) {
			if (v.getProperty("class").equals(type)) {
				return v;
			}
		}
		return null;
	}

	public String getNodeIdentifier(String identifier, String type) {
		for (Vertex v : graph.getVertices("identifier", identifier)) {
			if (v.getProperty("class").equals(type)) {
				return getIdentifier(v);
			}
		}
		return null;
	}

	public Map<String, String> getAllNodesFromClass(String classType) {
		Map<String, String> result = new HashMap<String, String>();
		for (Iterator<Vertex> iterator = graph.query().has("class", classType).vertices().iterator(); iterator
				.hasNext();) {
			Vertex v = iterator.next();
			String id = getIdentifier(v);
			String data = getData(v);
			if (id != null) {
				if (data != null) {
					result.put(id, data);
				} else {
					result.put(id, "");
				}
			}
		}
		return result;
	}

	public Vertex getParent(Vertex v) {
		for (Iterator<Edge> iterator2 = v.getEdges(Direction.IN).iterator(); iterator2.hasNext();) {
			Edge e = iterator2.next();
			return e.getVertex(Direction.OUT);
		}
		return null;
	}

	public List<String> getChilds(String type, String id, String relation) {

		List<String> childs = new ArrayList<String>();

		for (Iterator<Vertex> iterator = graph.query().has("identifier", id).vertices().iterator(); iterator
				.hasNext();) {
			Vertex v = iterator.next();
			for (Iterator<Edge> iterator2 = v.query().direction(Direction.OUT).edges().iterator(); iterator2
					.hasNext();) {
				Edge e = iterator2.next();
				if (e.getLabel().equals(relation)) {
					childs.add(e.getVertex(Direction.IN).getProperty("identifier"));
				}
			}
		}
		return childs;
	}

	public LinkedList<String> getOrderedChilds(String type, String id, String relation) {

		LinkedList<String> childs = new LinkedList<String>();

		for (Iterator<Vertex> iterator = graph.query().has("identifier", id).vertices().iterator(); iterator
				.hasNext();) {
			Vertex v = iterator.next();

			for (Iterator<Edge> iterator2 = v.query().direction(Direction.OUT).edges().iterator(); iterator2
					.hasNext();) {
				Edge e = iterator2.next();
				if (e.getLabel().equals(relation)) {
					childs.add(e.getVertex(Direction.IN).getProperty("identifier"));
				}
			}
		}
		return childs;
	}

	/*
	 * 
	 * @SuppressWarnings("unchecked") public LinkedList<String>
	 * getOrderedChilds(String type, String e, String relation) {
	 * 
	 * LinkedList<String> childs = new LinkedList<String>(); Map<Integer,String>
	 * unorderedResults = new HashMap<Integer,String>(); OrientGraph graph =
	 * this.getGraph(); int max = 0; String query = "select outE('" + relation +
	 * "') from " + type + " where identifier = '" + e + "'"; for (OrientVertex
	 * vChildEdge : (Iterable<OrientVertex>) graph.command( new
	 * OCommandSQL(query)).execute()) {
	 * 
	 * Iterable<Object> it = vChildEdge.getProperty("outE"); for (Iterator<Object>
	 * iterator = it.iterator(); iterator.hasNext();) { Edge edge = (Edge)
	 * iterator.next(); String idc = getIdentifier((OrientElement)
	 * edge.getVertex(Direction.IN));
	 * 
	 * Integer index = edge.getProperty("index"); if (idc != null && !idc.equals(e))
	 * { unorderedResults.put(index, idc); if(index > max){ max = index; } } } }
	 * 
	 * for(int i = 0; i<= max; i++){ if(unorderedResults.containsKey(i)){
	 * childs.add(unorderedResults.get(i)); } } return childs; }
	 */

	public Map<String, String> getProperties(String id, String type) {
		Map<String, String> results = new HashMap<String, String>();
		Vertex v = this.getNode(id, type);
		Set<String> keys = v.getPropertyKeys();
		for (Iterator<String> iterator = keys.iterator(); iterator.hasNext();) {
			String key = iterator.next();
			String value = v.getProperty(key);
			if (value != null) {
				results.put(key, v.getProperty(key));
			}
		}
		return results;
	}

	@Override
	public String toString() {
		String s = "";
		for (Iterator<Vertex> iterator = graph.getVertices().iterator(); iterator.hasNext();) {
			Vertex v = iterator.next();
			s.concat("- " + v + " " + v.getEdges(Direction.OUT, "realized") + "\n");
		}
		return s;
	}

	public static String getIdentifier(Element elem) {
		return elem.getProperty("identifier");
	}

	public static String getData(Element elem) {
		return elem.getProperty("data");
	}

	public static String getOrder(Element elem) {
		return elem.getProperty("order");
	}

	public static Boolean isValid(Element elem) {
		return Boolean.valueOf(elem.getProperty("valid"));
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public Set<String> getNodeTypes() {
		return nodeTypes;
	}

	public void setNodeTypes(Set<String> nodeTypes) {
		this.nodeTypes = nodeTypes;
	}

	public Set<String> getRelationTypes() {
		return relationTypes;
	}

	public void setRelationTypes(Set<String> relationTypes) {
		this.relationTypes = relationTypes;
	}

	public Graph getGraph() {
		return graph;
	}

	public void setGraph(Graph graph) {
		this.graph = graph;
	}

}
