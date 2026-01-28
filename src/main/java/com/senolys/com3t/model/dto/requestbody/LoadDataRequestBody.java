package com.senolys.com3t.model.dto.requestbody;


import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "All necessary information to perform a conversion of MARC notices to RDF/XML. All filepath are relative to the MinIO bucket specified by the projectId.")
public class LoadDataRequestBody extends ProjectActionRequestBody{

	@Schema(description = "A list of .raw files of MARC notices to process. ")
	@NotEmpty(message = "The sources should not be empty.")
	private List<String> sources;
}
