package com.senolys.com3t.model.dto.requestbody;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import jakarta.validation.constraints.Pattern;

@EqualsAndHashCode(callSuper = true)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class FullMigrationRequestBody extends AnalysisRequestBody{

	@Schema(description = "The file of the rules of conversion")
	@NotNull(message = "The rules relative file path should not be null.")
	private String rules;

	@Schema(description = "The outcoming file")
	@NotNull(message = "The outcoming relative file path should not be null.")
	private String outcoming;

	@Schema(description = "The base URI to override entity URIs in the export (optional, must be a valid HTTP/HTTPS URL)")
	@Pattern(regexp = "^https?://.*", message = "baseURI must be a valid HTTP/HTTPS URL")
	private String baseURI;
}
