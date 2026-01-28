package com.senolys.com3t.model.dto.requestbody;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.AccessLevel;
import lombok.Getter;

public class ProjectActionRequestBody extends ProjectRequestBody{
	@Schema(description = "The url of the webhook the service call POST on when the process is complete")
	@NotNull(message = "The Webhook URL should not be null.")
	@Getter(AccessLevel.PUBLIC)
	private String webhookUrl;

}
