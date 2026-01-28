package com.senolys.com3t.model.dto.requestbody;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class ProjectRequestBody {

	@Schema(description = "The project id.")
	@NotNull(message = "The projectId should not be null.")
	@Getter(AccessLevel.PUBLIC)
	private String projectId;
}
