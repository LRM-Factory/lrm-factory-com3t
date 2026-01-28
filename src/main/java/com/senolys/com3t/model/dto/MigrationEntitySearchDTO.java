package com.senolys.com3t.model.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@Data
@NoArgsConstructor
public class MigrationEntitySearchDTO {

	private String id;
	private String type;
	private String title;

	public static class Builder{
		private String id;
		private String type;
		private String title;

		public Builder(String id, String type) {
			this.id = id;
			this.type = type;
		}

		public void setTitle(String title) {
			this.title = title;
		}

		public MigrationEntitySearchDTO build(){
			return new MigrationEntitySearchDTO(id, type, title);
		}
	}

}
