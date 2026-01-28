package com.senolys.com3t.controller;


import com.senolys.com3t.model.JobStatus;
import com.senolys.com3t.service.JobStatusService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.simpleframework.xml.Path;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/jobs")
@Tag(name = "Job status API")
public class JobStatusController {

	@Autowired
	private JobStatusService service;

	@Operation(summary = "Get all jobs")
	@ApiResponses(value = {
		@ApiResponse(
			responseCode = "200",
			description = "A list of jobs and their status",
			content = {
				@Content(
					mediaType = "application/json",
					array = @ArraySchema(schema = @Schema(implementation = JobStatus.class))
				)
			}
		)
	})
	@GetMapping
	public List<JobStatus> all(){
		return service.getAll();
	}



	@Operation(summary = "Get job info")
	@ApiResponses(value = {
		@ApiResponse(
			responseCode = "200",
			description = "A job status info",
			content = {
				@Content(
					mediaType = "application/json",
					schema = @Schema(implementation = JobStatus.class)
				)
			}
		),
	})
	@GetMapping("/{id}")
	public JobStatus one(@PathVariable Long id){
		return service.getOne(id);
	}

}
