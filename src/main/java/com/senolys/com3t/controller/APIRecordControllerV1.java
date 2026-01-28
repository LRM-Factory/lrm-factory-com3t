package com.senolys.com3t.controller;

import com.fasterxml.jackson.core.JsonFactory;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.exc.StreamReadException;
import com.fasterxml.jackson.databind.DatabindException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.senolys.com3t.input.RecordCatalog;
import com.senolys.com3t.input.analysis.model.DocumentRecord;
import com.senolys.com3t.input.analysis.model.RecordBuffer;
import com.senolys.com3t.input.format.Metadata;
import com.senolys.com3t.input.format.MetadataRepository;
import com.senolys.com3t.model.dto.*;
import com.senolys.com3t.service.Com3tService;
import com.senolys.com3t.service.RecordStorageService;
import com.senolys.com3t.service.util.JSONUtil;
import io.swagger.v3.oas.annotations.Hidden;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Main REST controller of the application. Should be RestFul with versionning on URLs
 *
 * @author SENOLYS
 */
@RestController
@RequestMapping("/v1")
@Hidden
public class APIRecordControllerV1 {

	@Autowired
	private RecordStorageService storageService;

	@Value("${basepath}")
	private String basepath;

	@Autowired
	private Com3tService com3tService;

	Logger logger = LoggerFactory.getLogger(APIRecordControllerV1.class);

	@Operation(summary = "Create a project")
	@ApiResponses(value = {@ApiResponse(responseCode = "200", description = "[project] has been created", content = {
			@Content(mediaType = "application/json", schema = @Schema(implementation = String.class))})})
	@PostMapping("/{project}/create")
	public String postProjectCreate(@Parameter(required = true, description = "Project identifier") @PathVariable("project") final String project) throws IOException, InterruptedException {

		ObjectMapper objectMapper = new ObjectMapper();

		File directory = new File(basepath);
		if (!directory.exists()) {
			directory.mkdir();
		}

		File f = new File(basepath + "/" + project + ".json");
		if (f.exists() && !f.isDirectory()) {
			return project + " already exists";
		} else {
			RecordCatalog catalog = new RecordCatalog();
			catalog.setId(project);
			catalog.setMetadataRepository(new MetadataRepository());
			catalog.getMetadataRepository().setFields(new ArrayList<Metadata>());

			String catalogJsonString = objectMapper.writeValueAsString(catalog);
			FileWriter projectFileWrite = new FileWriter(basepath + project + ".json");
			projectFileWrite.write(catalogJsonString);
			projectFileWrite.close();
			Thread.sleep(1000);
			return project + " has been created";

		}
	}

	@Operation(summary = "Add an JSON Array Of one or Several Record Metadata (metagroup, code, value, isMultiple)")
	@ApiResponses(value = {@ApiResponse(responseCode = "200", description = "Added [number] new metadata and updated [number] metadata for project. ([project] has now a total of [number] metadata)", content = {
			@Content(mediaType = "application/json", schema = @Schema(implementation = MetadataDTO.class))})})
	@PostMapping("/{project}/record-metadata")
	public String postRecordMetadata(@Parameter(required = true, description = "JSON Array of Metadata DTO (metagroup, code, value, isMultiple)") @RequestBody String metadataRepository,
									 @Parameter(required = true, description = "Project identifier") @PathVariable("project") final String project)
			throws IOException, InterruptedException {

		ObjectMapper objectMapper = new ObjectMapper();

		// Extract the project from file
		RecordCatalog catalog = new ObjectMapper().readValue(new File(basepath + project + ".json"),
				RecordCatalog.class);

		// Read the metadata repository from user
		JsonParser parser = new JsonFactory().createParser(metadataRepository);
		List<MetadataDTO> myObjects = objectMapper.readValue(parser,
				objectMapper.getTypeFactory().constructCollectionType(List.class, MetadataDTO.class));

		// Add/Override the metadata
		Map<String, Metadata> existingMetadataList = new HashMap<String, Metadata>();
		if (catalog.getMetadataRepository().getFields() != null) {
			for (Metadata m : catalog.getMetadataRepository().getFields()) {
				existingMetadataList.put(m.getCode(), m);
			}
		} else {
			catalog.getMetadataRepository().setFields(new ArrayList<Metadata>());
		}

		Integer count = 0;
		Integer updateCount = 0;
		for (Object object : myObjects) {
			MetadataDTO m = (MetadataDTO) object;
			if (existingMetadataList.containsKey(m.getCode())) {
				Metadata exisitingMetadata = existingMetadataList.get(m.getCode());
				exisitingMetadata.setMetaGroup(m.getMetagroup());
				exisitingMetadata.setValue(m.getValue());
				exisitingMetadata.setMultiple(m.getMultiple());
				updateCount = updateCount + 1;
			} else {
				existingMetadataList.put(m.getCode(),
						new Metadata(m.getMetagroup(), m.getValue(), m.getCode(), m.getMultiple()));
				count = count + 1;
			}
		}

		catalog.getMetadataRepository().setFields(new ArrayList<Metadata>(existingMetadataList.values()));

		// Save the catalog as file
		String catalogJsonString = objectMapper.writeValueAsString(catalog);
		FileWriter projectFileWrite = new FileWriter(basepath + project + ".json");
		projectFileWrite.write(catalogJsonString);
		projectFileWrite.close();
		Thread.sleep(1000);

		return "Added " + count + " new metadata and updated " + updateCount + " metadata for project " + project
				+ ". (Project has now a total of " + catalog.getMetadataRepository().getFields().size() + " metadata)";
	}

	@Operation(summary = "Post a Record to be indexed for a given project")
	@ApiResponses(value = {@ApiResponse(responseCode = "200", description = "Project [project] has indexed a new record using index id: [id]", content = {
			@Content(mediaType = "application/json", schema = @Schema(implementation = DocumentRecord.class))})})
	@PostMapping("/{project}/record")
	public String postDocumentRecord(@Parameter(required = true, description = "The bibliographic record DTO") @RequestBody DocumentRecord record,
									 @Parameter(required = true, description = "Project identifier") @PathVariable("project") final String project) {


		String newDocumentId = storageService.saveDocumentRecord(record, project);

		return "Project " + project + " has indexed a new record using index id: " + newDocumentId;

	}


	/**
	 * Get all records from one project
	 *
	 * @param project
	 * @return
	 * @throws StreamReadException
	 * @throws DatabindException
	 * @throws IOException
	 */
	@Operation(summary = "Get all records already indexed for a given project")
	@ApiResponses(value = {@ApiResponse(responseCode = "200", description = "[Return a JSON Array of Record DTOs]", content = {
			@Content(mediaType = "application/json", schema = @Schema(implementation = DocumentRecord.class))})})
	@GetMapping("/{project}/records")
	public String getCatalogRecordsFromProject(@Parameter(required = true, description = "Project identifier") @PathVariable("project") final String project) throws StreamReadException, DatabindException, IOException {

		RecordListDTO result = new RecordListDTO(storageService.extractDocumentRecordsFromSearchByOneAttribute("project", project));

		return JSONUtil.prettyJson(result);

	}

	@Operation(summary = "Get a global analysis of a project which contains a catalog of records")
	@ApiResponses(value = {@ApiResponse(responseCode = "200", description = "[Return a JSON Object with statistics]", content = {
			@Content(mediaType = "application/json", schema = @Schema(implementation = GlobalAnalysisDTO.class))})})
	@GetMapping("/{project}/analysis")
	public String getCatalogAnalysis(
			@Parameter(required = true, description = "Project identifier") @PathVariable("project") final String project
	) throws IOException {


		// Extract the project from file
		RecordCatalog catalog = new ObjectMapper().readValue(new File(basepath + project + ".json"),
				RecordCatalog.class);

		List<DocumentRecord> records = storageService.extractDocumentRecordsFromSearchByOneAttribute("project",
				project);

		RecordBuffer buffer = new RecordBuffer();
		buffer.setRecords(new ArrayList<DocumentRecord>());
		buffer.getRecords().addAll(records);

		List<RecordBuffer> buffers = new ArrayList<RecordBuffer>();
		buffers.add(buffer);

		catalog.setBuffers(buffers);
		catalog.analyzeMetadata();

		return JSONUtil.prettyJson(GlobalAnalysisDTO.generateGlobalAnalysisFromDetailedAnalysis(catalog.getAnalysis()));

	}
}
