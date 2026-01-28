package com.senolys.com3t.model.dto.requestbody;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@EqualsAndHashCode(callSuper = true)
@Data
@AllArgsConstructor
@NoArgsConstructor
public class AnalysisRequestBody extends ProjectActionRequestBody{
	@Schema(description = "The metadata file which describes known MARC fields")
	@NotNull(message = "The incoming metadata relative file path should not be null.")
	@Getter(AccessLevel.PUBLIC)
	private String incoming;
}
