package com.senolys.com3t.model.dto;

import com.senolys.com3t.migration.model.out.MigrationEntity;
import com.senolys.com3t.migration.model.out.OntologyVocabulary;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.commons.math3.util.Pair;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MigrationEntityDTO {
	private String id;
	private String type;
	private String title;
	private List<Pair<String, String>> attributes;
	private List<Pair<String, MigrationEntityDTO>>relationships;

	public static class Builder{

		private String id;
		private String type;
		private String title;
		private List<Pair<String, String>> attributes = new ArrayList<>();
		private List<Pair<String, MigrationEntityDTO>>relationships = new ArrayList<>();

		public Builder(String id, String type) {
			this.id = id;
			this.type = type;
		}

		public void addAttribute(String type, String value){
			this.attributes.add(new Pair<>(type, value));
		}

		public void addRelationship(String type, MigrationEntityDTO relationship){
			this.relationships.add(new Pair<>(type, relationship));
		}

		public void setTitle(String title) {
			this.title = title;
		}

		public MigrationEntityDTO build(){

			List<Pair<String, String>> sortedAttrs = attributes.stream().sorted(Comparator.comparing(Pair::getFirst)).toList();
			List<Pair<String, MigrationEntityDTO>> sortedRels = relationships.stream().sorted(Comparator.comparing(Pair::getFirst)).toList();

			return new MigrationEntityDTO(id, type, title, sortedAttrs, sortedRels);
		}

	}

}
