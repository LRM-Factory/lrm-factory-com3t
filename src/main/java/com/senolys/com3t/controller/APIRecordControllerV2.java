package com.senolys.com3t.controller;

import com.senolys.com3t.input.analysis.core.Statistics;
import com.senolys.com3t.input.analysis.core.StatisticsVocabulary;
import com.senolys.com3t.model.JobStatus;
import com.senolys.com3t.model.dto.*;
import com.senolys.com3t.model.dto.requestbody.LoadDataRequestBody;
import com.senolys.com3t.model.dto.requestbody.MigrationRequestBody;
import com.senolys.com3t.model.dto.requestbody.ProjectActionRequestBody;
import com.senolys.com3t.model.dto.requestbody.ProjectRequestBody;
import com.senolys.com3t.service.*;
import com.senolys.com3t.service.util.DataLoaderToken;
import com.senolys.com3t.service.util.JSONUtil;
import com.senolys.com3t.storage.s3.S3StorageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.callbacks.Callback;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;

/**
 * Main REST controller of the application. Should be RestFul with versionning on URLs
 *
 * @author SENOLYS
 */
@RestController
@RequestMapping("/v2")
@Tag(name = "LRM Factory v2")
public class APIRecordControllerV2 {

	@Autowired
	private RecordStorageService recordStorageService;

	@Autowired
	private EntityStorageService entityStorageService;

	@Autowired
	private S3StorageService s3StorageService;

	@Value("${basepath}")
	private String basepath;

	@Autowired
	private Com3tService com3tService;

	@Autowired
	private JobStatusService jobService;

	private final Logger logger = LoggerFactory.getLogger(APIRecordControllerV2.class);



	/**
	 * Load a catalog of records from a minIO bucket
	 *
	 * @param body
	 * @return
	 */
	@Operation(summary = "Load a catalog of records from a minIO bucket.")
	@ApiResponses(value = {
			@ApiResponse(responseCode = "200", description = "The upload was accepted", content = {
					@Content(mediaType = "application/json", schema = @Schema(implementation = ProjectMessageDTO.class))}),
			@ApiResponse(responseCode = "422", description = "One or more of the parameters are wrong"),
			@ApiResponse(responseCode = "500", description = "An internal server error has occurred"),
			@ApiResponse(responseCode = "423", description = "A loading job is already running, please try again later")
	})
	@PostMapping("/project/records/load-file")
	@Callback(callbackUrlExpression = "$request.body.webhookUrl", name = "Callback when data is loaded", operation =
	@Operation(method = "post", description = "Data is loaded. The callback responds with the number of notices loaded", requestBody =
	@io.swagger.v3.oas.annotations.parameters.RequestBody(content =
	@Content(mediaType = "application/json", schema = @Schema(implementation = CallbackDTOv2Load.class))
	)
	)
	)
	public String loadProjectRecordsFiles(
			@Parameter(required = true, description = "The project id and the file to load in the corresponding minIO bucket")
			@Valid @RequestBody LoadDataRequestBody body
	) throws InterruptedException {

		if (s3StorageService.areFilesUnknown(body.getProjectId(), body.getSources().toArray(new String[0]))) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "The bucket wasn't found or one of the files doesn't exists");
		}

		if (DataLoaderToken.getInstance().tryGetToken()) {
			try {
				com3tService.loadDataAsync(body.getProjectId(), body.getSources(), body.getWebhookUrl(), ApiVersion.V2);
			} catch (Exception e) {
				DataLoaderToken.getInstance().releaseToken();
				throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "An error occurred, please try again later");
			}
		} else {
			throw new ResponseStatusException(HttpStatus.LOCKED, "A loading job is already running, please try later.");
		}

		return JSONUtil.prettyJson(new ProjectMessageDTO(body.getProjectId(), "The data you submitted is getting " +
				"loaded. You will be notified when the task is complete"));
	}

	/**
	 * Clear project records
	 *
	 * @param body
	 * @return
	 */
	@Operation(summary = "Delete records of a project")
	@ApiResponses(value = {
			@ApiResponse(responseCode = "200", description = "Confirm if the upload was accepted", content = {
					@Content(mediaType = "application/json", schema = @Schema(implementation = ProjectMessageDTO.class))}),
			@ApiResponse(responseCode = "422", description = "One or more of the parameters are wrong")
	})
	@PostMapping("/project/records/clear")
	public String clearProjectRecords(
			@Parameter(required = true, description = "The project id") @Valid @RequestBody ProjectRequestBody body
	) throws InterruptedException {
		logger.info("[COMET] START - Clear project records");
		recordStorageService.deleteElasticRecordsByProject(body.getProjectId());
		logger.info("[COMET] DONE - Clear project records");

		return JSONUtil.prettyJson(new ProjectMessageDTO(body.getProjectId(), "The records of the specified project have been deleted"));
	}

	/**
	 * Clear project entities
	 *
	 * @param body
	 * @return
	 */
	@Operation(summary = "Delete entities of a project")
	@ApiResponses(value = {
			@ApiResponse(responseCode = "200", description = "Confirm if the upload was accepted", content = {
					@Content(mediaType = "application/json", schema = @Schema(implementation = ProjectMessageDTO.class))}),
			@ApiResponse(responseCode = "422", description = "One or more of the parameters are wrong")
	})
	@PostMapping("/project/entities/clear")
	public String clearProjectEntities(
			@Parameter(required = true, description = "The project id") @Valid @RequestBody ProjectRequestBody body
	) throws InterruptedException {
		logger.info("[COMET] START - Clear project entities");
		entityStorageService.deleteElasticRecordsByProject(body.getProjectId());
		logger.info("[COMET] DONE - Clear project entities");

		return JSONUtil.prettyJson(new ProjectMessageDTO(body.getProjectId(), "The entities of the specified project have been deleted"));
	}


	@Operation(summary = "Analyze a catalog of records.")
	@ApiResponses(value = {
			@ApiResponse(responseCode = "200", description = "The job is running", content = {
					@Content(mediaType = "application/json", schema = @Schema(implementation = ProjectMessageDTO.class))}),
			@ApiResponse(responseCode = "422", description = "One or more of the parameters are wrong"),
			@ApiResponse(responseCode = "500", description = "An internal server error has occurred")
	})
	@Callback(callbackUrlExpression = "$request.body.webhookUrl", name = "Callback when analysis is complete", operation =
	@Operation(method = "post", description = "analysis payload is sent", requestBody =
	@io.swagger.v3.oas.annotations.parameters.RequestBody(content =
	@Content(mediaType = "application/json", schema = @Schema(implementation = CallbackDTOv2Analysis.class))
	)
	)
	)
	@PostMapping("/project/analysis")
	public String analyze(
			@Parameter(required = true, description = "The project id") @Valid @RequestBody MigrationRequestBody body
	) {
		if (s3StorageService.areFilesUnknown(body.getProjectId(), body.getRules(), body.getIncoming())) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "The bucket wasn't found or one of the files doesn't exists");
		}

		try {
			logger.info("[COMET] START - Create analysis for project");
			com3tService.analyzeAsync(body.getProjectId(), body.getWebhookUrl(), body.getIncoming(), body.getRules(), null, ApiVersion.V2);
			logger.info("[COMET] DONE - Create analysis for project");
		} catch (Exception e) {
			throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "An error occurred, please try again later");
		}

		return JSONUtil.prettyJson(new ProjectMessageDTO(body.getProjectId(), "The analysis has started. " +
				"You will be notified when the task is complete"));
	}

	@Operation(summary = "Migrate a catalog of MARC records to LRM and export the RDF/XML file to the MinIO bucket ")
	@ApiResponses(value = {
			@ApiResponse(responseCode = "200", description = "The job is running", content = {
					@Content(mediaType = "application/json", schema = @Schema(implementation = ProjectMessageDTO.class))}),
			@ApiResponse(responseCode = "422", description = "One or more of the parameters are wrong"),
			@ApiResponse(responseCode = "500", description = "An internal server error has occurred")
	})
	@Callback(callbackUrlExpression = "$request.body.webhookUrl", name = "migration", operation =
	@Operation(method = "post", description = "migration is done and exported", requestBody =
	@io.swagger.v3.oas.annotations.parameters.RequestBody(content =
	@Content(mediaType = "application/json", schema = @Schema(implementation = CallbackDTOv2Migrate.class))
	)
	)
	)
	@PostMapping("/project/migration/create")
	public String migrationCreate(
			@Parameter(required = true, description = "The project and notifyUrl") @Valid @RequestBody MigrationRequestBody body
	) {

		if (s3StorageService.areFilesUnknown(body.getProjectId(), body.getRules(), body.getIncoming())) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "The bucket wasn't found or one of the files doesn't exists");
		}
		try {
			logger.info("[COMET] START - Create migration for project");
			com3tService.migrateAsync(body.getProjectId(), body.getWebhookUrl(), body.getIncoming(), body.getRules(), null, ApiVersion.V2);
			logger.info("[COMET] DONE - Create migration for project");
		} catch (Exception e) {
			throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "An error occurred, please try again later");
		}

		return JSONUtil.prettyJson(new ProjectMessageDTO(body.getProjectId(), "The migration has started. " +
				"You will be notified when the task is complete"));
	}

	@Operation(summary = "Export a migration to LRM/RDF format.")
	@ApiResponses(value = {
			@ApiResponse(responseCode = "200", description = "The job is running", content = {
					@Content(mediaType = "application/json", schema = @Schema(implementation = ProjectMessageDTO.class))}),
			@ApiResponse(responseCode = "422", description = "One or more of the parameters are wrong"),
			@ApiResponse(responseCode = "500", description = "An internal server error has occurred")
	})
	@Callback(callbackUrlExpression = "$request.body.webhookUrl", name = "migration export", operation =
	@Operation(method = "post", description = "migration is exported", requestBody =
	@io.swagger.v3.oas.annotations.parameters.RequestBody(content =
	@Content(mediaType = "application/json", schema = @Schema(implementation = CallbackDTOv2Export.class))
	)
	)
	)
	@PostMapping("/project/migration/export")
	public String exportMigration(
			@Parameter(required = true, description = "The project and notifyUrl") @Valid @RequestBody ProjectActionRequestBody body
	) {
		if (s3StorageService.areFilesUnknown(body.getProjectId())) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "The bucket wasn't found or one of the files doesn't exists");
		}
		try {
			logger.info("[COMET] START - Export migration for project");
			com3tService.exportAsync(body.getProjectId(), body.getWebhookUrl(), null, null, ApiVersion.V2);
			logger.info("[COMET] DONE - Export migration for project");
		} catch (Exception e) {
			throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "An error occurred, please try again later");
		}

		return JSONUtil.prettyJson(new ProjectMessageDTO(body.getProjectId(), "The export file is being built. " +
				"You will be notified when the task is complete"));
	}

	@Operation(summary = "Get project jobs")
	@ApiResponses(value = {
		@ApiResponse(
			responseCode = "200",
			description = "A list of found jobs and their status for the project",
			content = {
				@Content(
					mediaType = "application/json",
					array = @ArraySchema(schema = @Schema(implementation = JobStatus.class))
				)
			}
		),
	})
	@GetMapping("/project/{projectId}/jobs")
	public List<JobStatus> getJobs(
			@Parameter(required = true, description = "The project id") @PathVariable String projectId
	) {
		return jobService.getByProject(projectId);
	}

	@Operation(summary = "Get all projects in db and their records count")
	@ApiResponses(value = {
			@ApiResponse(
					responseCode = "200",
					description = "A list of projects names and records count",
					content = {
							@Content(
									mediaType = "application/json",
									array = @ArraySchema(schema = @Schema(implementation = ProjectCountDTO.class))
							)
					}
			),
	})
	@GetMapping("/projects")
	public List<ProjectCountDTO> getProjects(){
		return recordStorageService.getProjects().entrySet().stream()
				.map(it -> new ProjectCountDTO(it.getKey(), it.getValue()))
				.toList();
	}


	/**
	 * Callbacks objects
	 */
	private static class CallbackDTOv2Load extends CallbackDTOv2<DataLoadedDTO> {
	}

	private static class CallbackDTOv2Analysis extends CallbackDTOv2<Map<StatisticsVocabulary, List<Statistics>>> {
	}

	private static class CallbackDTOv2Migrate extends CallbackDTOv2<ProjectMessageDTO> {
	}

	private static class CallbackDTOv2Export extends CallbackDTOv2<ProjectMessageDTO> {
	}

}
