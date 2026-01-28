package com.senolys.com3t.migration;

import com.senolys.com3t.migration.model.Project;
import com.senolys.com3t.migration.model.out.MigrationEntity;
import com.senolys.com3t.model.dto.BatchStatistics;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Migration {

	private Project project;
	private List<MigrationEntity> data;
	private Map<String, String> equivalences;
	private Map<String, Integer> entityFrequency;
	private List<String> unusedCasesRefs;
	private int countDeduplicated = 0;
	private int casesCount;
	private BatchStatistics stats;
}
