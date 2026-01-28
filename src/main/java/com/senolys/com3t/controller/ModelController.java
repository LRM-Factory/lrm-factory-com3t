package com.senolys.com3t.controller;


import com.fasterxml.jackson.databind.ObjectMapper;
import com.senolys.com3t.migration.model.system.CaseModelDTO;
import com.senolys.com3t.model.dto.requestbody.MigrationRequestBody;
import com.senolys.com3t.service.util.FilePathUtil;
import com.senolys.com3t.storage.s3.S3StorageService;
import io.swagger.v3.oas.annotations.Hidden;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.File;

@RestController
@RequestMapping("/model")
@Hidden
public class ModelController {

	@Autowired
	private S3StorageService storageService;

	private final Logger logger = LoggerFactory.getLogger(ModelController.class);

	@Operation(summary = "Reformat a Model JSON file, from a MinIO bucket")
	@ApiResponses(value = {
			@ApiResponse(responseCode = "200", description = "The job is running", content = {
					@Content(mediaType = "application/json", schema = @Schema(implementation = CaseModelDTO.class))}),
			@ApiResponse(responseCode = "500", description = "An internal server error has occurred")
	})
	@PostMapping("/reformat")
	public CaseModelDTO reformat(@RequestBody @Valid MigrationRequestBody body) throws Exception {
		String projectId = body.getProjectId();
		String rulesPath = body.getRules();


		// Prepare the initial model
		// Download the metadata repository (to read record)
		String localFilename = FilePathUtil.getLocalTempFilename(projectId, rulesPath);
		ClassPathResource modelClassPath = storageService.downloadAndReplaceTempFile(projectId, rulesPath, localFilename);
		File model = new File(modelClassPath.getPath());

		ObjectMapper mapper = new ObjectMapper();
		CaseModelDTO modelDTO = mapper.readValue(model, CaseModelDTO.class);


		if (model.exists() && model.delete()) {
			logger.info("[COMET] - Model file was removed");
		}

		return modelDTO;
	}
}
