package com.senolys.com3t.model.dto.requestbody;

import com.senolys.com3t.model.enums.EntityType;
import io.swagger.v3.oas.annotations.Parameter;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DeduplicationRequestBody {
	@Parameter(required = true)
	private String projectId;
	@Parameter(required = true)
	private EntityType entityType;
	@Parameter(required = true)
	private String notifyUrl;
}
