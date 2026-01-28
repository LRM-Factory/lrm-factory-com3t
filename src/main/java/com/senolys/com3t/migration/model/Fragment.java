package com.senolys.com3t.migration.model;

import java.util.ArrayList;
import java.util.List;

import com.senolys.com3t.migration.model.condition.Condition;

public class Fragment extends PackedObject{
	
	private List<Mapping> mappings;
	
	private List<Condition> conditions;
	
	private List<Statistic> statistics;
	
	private List<Log> logs;
	
	private List<Fragment> childs;

	public Fragment() {
		super();
		this.setMappings(new ArrayList<Mapping>());
		this.setConditions(new ArrayList<Condition>());
		this.setStatistics(new ArrayList<Statistic>());
		this.setLogs(new ArrayList<Log>());
		this.setChilds(new ArrayList<Fragment>());
	}

	public List<Mapping> getMappings() {
		return mappings;
	}

	public void setMappings(List<Mapping> mappings) {
		this.mappings = mappings;
	}

	public List<Condition> getConditions() {
		return conditions;
	}

	public void setConditions(List<Condition> conditions) {
		this.conditions = conditions;
	}

	public List<Statistic> getStatistics() {
		return statistics;
	}

	public void setStatistics(List<Statistic> statistics) {
		this.statistics = statistics;
	}

	public List<Log> getLogs() {
		return logs;
	}

	public void setLogs(List<Log> logs) {
		this.logs = logs;
	}

	public List<Fragment> getChilds() {
		return childs;
	}

	public void setChilds(List<Fragment> childs) {
		this.childs = childs;
	}
}
