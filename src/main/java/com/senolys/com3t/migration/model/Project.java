package com.senolys.com3t.migration.model;

import com.senolys.com3t.input.Catalog;
import com.senolys.com3t.input.RecordCatalog;
import com.senolys.com3t.input.analysis.core.Statistics;
import com.senolys.com3t.input.analysis.core.StatisticsVocabulary;
import com.senolys.com3t.input.format.MetadataRepository;
import com.senolys.com3t.input.util.MARCUtils;
import com.senolys.com3t.io.graph.ExplorationGraph;
import com.senolys.com3t.model.dto.UnkownMetadatasDTO;
import com.senolys.com3t.model.dto.UnmappedMetadatasDTO;

import java.io.IOException;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

import org.apache.commons.lang3.tuple.Pair;

public class Project extends PackedObject {

	public final static String URI = "http://syrtisenrichment#project";

	private Catalog catalog;

	private MetadataRepository metadataRepository;

	private MARCUtils utils;

	private Set<String> mappedViews;

	private Map<StatisticsVocabulary, List<Statistics>> statistics;

	private Boolean migration = false;

	private Map<String, Integer> entityFrequency = new HashMap<>();

	private Map<String, Integer> mappingFrequency = new HashMap<>();

	private Map<String, ExtractedDataset> datasets = new HashMap<>();

	private IntegrationEntity selected;

	private Map<String, Set<Pattern>> patterns = new HashMap<>();

	private Map<String, IntegrationEntity> extracted = new HashMap<>();

	private ExplorationGraph frontGraph;

	private Boolean save = true;

	private Boolean automated = false;

	// private Map<String,Map<String,ExtractedDataset>> validatedPatterns = new HashMap<String,Map<String,ExtractedDataset>>();

	/**
	 * Temporary configuration. Should be filled by database only
	 */
	private ModelConfiguration configuration;

	public void initializeImport(RecordCatalog catalog) throws IOException {

		// Manage the identifier of the project
		final String token = ThreadLocalRandom.current().nextInt(10, 100 + 1) + UUID.randomUUID().toString().substring(0, 2);
		final String id = catalog.getId();
		this.setIdentifier(token + "-"
				+ id.replaceAll("[^a-zA-Z0-9]+", "").toLowerCase());

		// add other information of the project
		this.setName("My dummy migration project");
		this.metadataRepository = catalog.getMetadataRepository();
		this.mappedViews = new HashSet<>();

		// manage the catalog of the project
		this.setCatalog(catalog);
		this.statistics = new HashMap<>();
	}

	/**
	 * Standard initialization of a project from an external request (name, catalog file and mappings)
	 *
	 * @param request    The request with needed parameters to initialize the project
	 * @param forcedPath
	 * @param basepath
	 * @param sm         Used to add hard-coded specific mappings
	 * @throws IOException
	 */
    /*public void initialize(final ProjectRequest request, final String basepath) throws IOException {

        this.setName(request.getName());

        // Construct the mapping (metadata) repository from csv file
        String mappingsPath = "";
        if (request.getMappings() != null) {
            mappingsPath = this.saveFile(request.getMappings(), basepath);
            logger.info("Saving mapping file to " + mappingsPath);
            this.metadataRepository = new MetadataRepository(new ClassPathResource(mappingsPath).getInputStream());
            deleteFile(mappingsPath);
        }

        // Download and import the file catalog of the project
        String catalogPath = "";
        String catalogfile = "";
        if (request.getCatalog() != null) {
            catalogPath = this.saveFile(request.getCatalog(), basepath);
            catalogfile = request.getCatalog().getOriginalFilename();
            this.setCatalog(CatalogInstanciator.openCatalog(basepath, Type.MARCXML, catalogPath, metadataRepository));
            logger.info("Saving catalog file to " + catalogPath);
        }

        // Manage the identifier of the project
        final String token = String.valueOf(ThreadLocalRandom.current().nextInt(5 * 1000, 10 * 1000 + 1));
        String id = request.getName();
        id += catalogfile.substring(0, catalogfile.length() / 2 + 1);
        this.setIdentifier(token + "-"
                           + id.replaceAll("[^a-zA-Z0-9]+", "").toLowerCase());

        // Initialize other private variables
        this.mappedViews = new HashSet<>();
        this.statistics = new HashMap<>();
    }*/

    /*public IntegrationEntity extractLocalEntity(final String uri, final EntityRepository repository) {

        final ElasticsearchManager search = new ElasticsearchManager(repository);
        final ElasticEntity e = search.getRepository().findByIdentifier(uri);
        final IntegrationEntity ie = new IntegrationEntity(e.getIdentifier(), "local");
        ie.setReference("Creation");
        ie.setType(OntologyRepository.getObjectFromName(OntologyVocabulary.WORK.name()).getUri());
        for (final Property property : e.getAttributes()) {
            final Property p = property;
            ie.getProperties().add(new IntegrationProperty(p.getUri(), p.getValue()));
        }
        // prepare related entities
        final Integer creatorIndex = null;
        ElasticEntity creator = null;
        final List<ElasticEntity> related = new ArrayList<>();
        for (final Property property : e.getRelationships()) {
            final Property p = property;

            final String localIdentifier = p.getValue().substring(p.getValue().lastIndexOf("#") + 1, p.getValue().length());
            final ElasticEntity temp = search.getRepository().findByIdentifier(localIdentifier);
            if (creatorIndex == null && p.getUri().equals(OntologyRepository.getObjectFromName(OntologyVocabulary.creator.name()).getUri())) {
                creator = temp;
            }
            related.add(temp);
        }
        int i = 0;
        final Map<String, IntegrationEntity> relatedInstance = new HashMap<>();
        for (final ElasticEntity entity2 : related) {
            final ElasticEntity entity = entity2;
            final String localIdentifier = entity.getIdentifier().substring(entity.getIdentifier().lastIndexOf("#") + 1, entity.getIdentifier().length());

            final IntegrationEntity rie = new IntegrationEntity(localIdentifier, "local");
            if (creator != null && creator.getIdentifier().equals(entity.getIdentifier())) {
                // System.out.println("OK assign Creator to "+entity.getIdentifier());
                rie.setReference("Creator");
            }
            rie.setType(entity.getType());
            for (final Property property : entity.getAttributes()) {
                final Property p = property;
                rie.getProperties().add(new IntegrationProperty(p.getUri(), p.getValue()));
            }

            relatedInstance.put(localIdentifier, rie);
            i++;
        }

        for (final Property property : e.getRelationships()) {
            final Property p = property;
            final String localIdentifier = p.getValue().substring(p.getValue().lastIndexOf("#") + 1, p.getValue().length());
            // System.out.println("Assign related entity: "+localIdentifier);

            Boolean relationAlreayExist = false;
            for (final IntegrationRelation integrationRelation : ie.getRelations()) {
                final IntegrationRelation relation = integrationRelation;
                if (relation.getUri().equals(p.getUri()) && relation.getTarget().getIdentifier().equals(relatedInstance.get(localIdentifier).getIdentifier())) {
                    relationAlreayExist = true;
                    break;
                }
            }

            if (!relationAlreayExist) {
                ie.getRelations().add(new IntegrationRelation(p.getUri(), relatedInstance.get(localIdentifier)));
            }
        }

        return ie;
    }

    public MigrationResult getMigrationResults(final EntityRepository repository, final String query) {

        final MigrationResult result = new MigrationResult();
        final ElasticsearchManager search = new ElasticsearchManager(repository);
        final int pageLimit = 10;
        final int pageNumber = 0;
        Page<ElasticEntity> page = null;
        if (query != null) {
            page = search.getRepository().findByDescription(query, PageRequest.of(pageNumber, pageLimit, Sort.unsorted()));
        } else {
            page = search.getRepository().findAll(PageRequest.of(pageNumber, pageLimit, Sort.unsorted()));
        }
        final Map<String, ElasticEntity> works = new HashMap<>();
        final Map<String, ElasticEntity> creators = new HashMap<>();
        works.putAll(assignEntities(page.getContent(), OntologyVocabulary.WORK.name()));
        creators.putAll(assignEntities(page.getContent(), OntologyVocabulary.AGENT.name()));
        result.setWorks(works);
        result.setCreators(creators);
        return result;
    }

    private Map<String, ElasticEntity> assignEntities(final List<ElasticEntity> entities, final String type) {
        final Map<String, ElasticEntity> data = new HashMap<>();
        for (final ElasticEntity entity : entities) {
            final ElasticEntity e = entity;
            if (e.getType().equals(OntologyRepository.entity(type).getUri())) {
                // System.out.println("Ok type: "+e.getIdentifier());
                data.put(e.getIdentifier(), e);
            }
        }
        return data;
    }

    public MigrationResult getMigrationResult(final EntityRepository repository, final String uri) {

        final MigrationResult result = new MigrationResult();
        final ElasticsearchManager search = new ElasticsearchManager(repository);
        final int pageLimit = 50;
        int pageNumber = 0;
        Page<ElasticEntity> page = search.getRepository().findByProjectIdentifier(this.getIdentifier(), PageRequest.of(pageNumber, pageLimit, Sort.unsorted()));
        final Map<String, ElasticEntity> works = new HashMap<>();
        final Map<String, ElasticEntity> creators = new HashMap<>();

        do {
            works.putAll(assignEntity(page.getContent(), uri));
            creators.putAll(assignEntities(page.getContent(), OntologyVocabulary.AGENT.name()));
            page = search.getRepository().findByProjectIdentifier(this.getIdentifier(), PageRequest.of(++pageNumber, pageLimit, Sort.unsorted()));
        } while (page.hasNext());

        result.setWorks(works);
        result.setCreators(creators);
        return result;
    }

    private Map<String, ElasticEntity> assignEntity(final List<ElasticEntity> entities, final String uri) {
        final Map<String, ElasticEntity> data = new HashMap<>();
        for (final ElasticEntity entity : entities) {
            final ElasticEntity e = entity;
            // System.out.println("Compare "+uri+" with "+e.getIdentifier());
            if (uri.endsWith(e.getIdentifier())) {
                // System.out.println("Ok type: "+e.getIdentifier());
                data.put(e.getIdentifier(), e);
                break;
            }
        }
        return data;
    }

    public void initializeQuick(final QuickProjectRequest request, final String basepath) throws IOException {

        // Generate a random name
        final String randomName = String.valueOf(ThreadLocalRandom.current().nextInt(1 * 10, 1 * 100 + 1)) + UUID.randomUUID().toString().substring(0, 8);
        this.setName(randomName);

        // TODO The Mapping path should depend on the format
        this.metadataRepository = new MetadataRepository(new ClassPathResource(UtilFiles.UNIMARCMetaGroups).getInputStream());

        // Save the text of marc record into a file on disk.
        String marc = request.getMarc();
        
        final MultipartFile file = new MockMultipartFile(randomName, randomName, "text/plain", marc.getBytes());
        final String catalogPath = this.saveFile(file, basepath);
        final Type t = Type.MARCXML;
        this.setCatalog(CatalogInstanciator.openCatalog(basepath, t, catalogPath, metadataRepository));

        // Manage the identifier of the project
        final String token = String.valueOf(ThreadLocalRandom.current().nextInt(5 * 1000, 10 * 1000 + 1));
        final String id = randomName;
        this.setIdentifier(token + "-"
                           + id.replaceAll("[^a-zA-Z0-9]+", "").toLowerCase());

        // Initialize other private variables
        this.mappedViews = new HashSet<>();
        this.statistics = new HashMap<>();
    }


    private String saveFile(final MultipartFile file, final String basepath) {
        final String path = basepath + "/upload";
        if (file != null) {
            final String filepath = path + "/"
                                    + ThreadLocalRandom.current().nextInt(1 * 1000, 10 * 1000 + 1)
                                    + "-"
                                    + file.getOriginalFilename();
            try {
                file.transferTo(new File(filepath));
                return filepath;
            } catch (final IllegalStateException e) {
                e.printStackTrace();
            } catch (final IOException e) {
                e.printStackTrace();
            }
        }
        logger.info("Impossible to save the file " + file);
        return null;
    }

    private void deleteFile(final String path) {
        final File file = new File(path);
        if (!file.delete()) {
            System.out.println("Error: Unable to delete the file " + path);
        }
    }

    public void affectSameAs(final String identifier) {

        final IntegrationEntity ie = extracted.get(identifier);
        if (ie != null) {
            final String sameAs = "http://www.w3.org/2002/07/owl#sameAs";
            selected.getRelations().add(new IntegrationRelation(sameAs, ie));
            selected.getSourceExtractedSameAs().put(ie.getSource(), ie);
            extracted.remove(identifier);
        }

    }

    public String exportOneRelatedEntity(final String identifier) {

        // Found the real backend identifier
        String realId = null;
        for (final GraphNode graphNode : frontGraph.getNodes()) {
            final GraphNode node = graphNode;
            if (node.getId().equals(identifier)) {
                realId = node.getTitle();
            }
        }

        if (selected != null && realId != null) {
            if (selected.getIdentifier().equals(realId)) {
                return ModelConfiguration.getObjectAsJson(selected);
            } else {
                for (final IntegrationRelation integrationRelation : selected.getRelations()) {
                    final IntegrationRelation relation = integrationRelation;
                    if (relation.getTarget().getIdentifier().equals(realId)) {
                        return ModelConfiguration.getObjectAsJson(relation.getTarget());
                    }
                }
            }
        }

        return null;
    }

    public String exportEnrichmentAsJson() {

        if (selected != null) {

            Integer nodeCompt = 0;
            final Map<String, Integer> temp = new HashMap<>();
            frontGraph = new ExplorationGraph();

            final GraphNode nSelect = new GraphNode(String.valueOf(nodeCompt), selected.label(), selected.getIdentifier(), "#4286f4");
            frontGraph.getNodes().add(nSelect);
            temp.put(selected.getIdentifier(), nodeCompt);
            nodeCompt++;

            for (final IntegrationRelation integrationRelation : selected.getRelations()) {
                final IntegrationRelation relation = integrationRelation;

                // Create the new node
                if (!temp.containsKey(relation.getTarget().getIdentifier())) {
                    final GraphNode nGr = new GraphNode(String.valueOf(nodeCompt), relation.getTarget().label(), relation.getTarget().getIdentifier(), ColorUtil.LOCAL);
                    if (!relation.getTarget().getSource().equals("local")) {
                        nGr.setColor(ColorUtil.getColor(relation.getTarget().getSource()));
                    }

                    frontGraph.getNodes().add(nGr);
                    temp.put(relation.getTarget().getIdentifier(), nodeCompt);
                    nodeCompt++;
                }

                final GraphEdge edge = new GraphEdge();
                edge.setFrom(String.valueOf(temp.get(selected.getIdentifier())));
                edge.setTo(String.valueOf(temp.get(relation.getTarget().getIdentifier())));
                edge.setLabel(relation.cleanedUri());
                frontGraph.getEdges().add(edge);
            }

            return ModelConfiguration.getObjectAsJson(frontGraph);
        } else {
            return null;
        }
    }*/
	public Catalog getCatalog() {
		return catalog;
	}

	public void setCatalog(final Catalog catalog) {
		this.catalog = catalog;
	}

	public MetadataRepository getMetadataRepository() {
		return metadataRepository;
	}

	public void setMetadataRepository(final MetadataRepository metadataRepository) {
		this.metadataRepository = metadataRepository;
	}

	public Set<String> getMappedViews() {
		return mappedViews;
	}

	public void addMappedView(String view) {
		this.mappedViews.add(view);
	}

	public void setMappedViews(final Set<String> mappedViews) {
		this.mappedViews = mappedViews;
	}

	public Map<StatisticsVocabulary, List<Statistics>> getStatistics() {
		return statistics;
	}

	public void setStatistics(final Map<StatisticsVocabulary, List<Statistics>> statistics) {
		this.statistics = statistics;
	}

	public ModelConfiguration getConfiguration() {
		return configuration;
	}

	public void setConfiguration(final ModelConfiguration configuration) {
		this.configuration = configuration;
	}

	public Boolean getMigration() {
		return migration;
	}

	public void setMigration(final Boolean migration) {
		this.migration = migration;
	}

	public Map<String, Integer> getEntityFrequency() {
		return entityFrequency;
	}

	public void setEntityFrequency(final Map<String, Integer> entityFrequency) {
		this.entityFrequency = entityFrequency;
	}

	public Map<String, Integer> getMappingFrequency() {
		return mappingFrequency;
	}

	public void setMappingFrequency(final Map<String, Integer> mappingFrequency) {
		this.mappingFrequency = mappingFrequency;
	}

	public Map<String, ExtractedDataset> getDatasets() {
		return datasets;
	}

	public void setDatasets(final Map<String, ExtractedDataset> datasets) {
		this.datasets = datasets;
	}

	public IntegrationEntity getSelected() {
		return selected;
	}

	public void setSelected(final IntegrationEntity selected) {
		this.selected = selected;
	}

	public Map<String, IntegrationEntity> getExtracted() {
		return extracted;
	}

	public void setExtracted(final Map<String, IntegrationEntity> extracted) {
		this.extracted = extracted;
	}

	public ExplorationGraph getFrontGraph() {
		return frontGraph;
	}

	public void setFrontGraph(final ExplorationGraph frontGraph) {
		this.frontGraph = frontGraph;
	}

	public Map<String, Set<Pattern>> getPatterns() {
		return patterns;
	}

	public void setPatterns(final Map<String, Set<Pattern>> patterns) {
		this.patterns = patterns;
	}

	public Boolean getSave() {
		return save;
	}

	public void setSave(final Boolean save) {
		this.save = save;
	}

	public Boolean getAutomated() {
		return automated;
	}

	public void setAutomated(final Boolean automated) {
		this.automated = automated;
	}

	public MARCUtils getUtils() {
		return utils;
	}

	public void setUtils(MARCUtils utils) {
		this.utils = utils;
	}

    public void addStats(Pair<UnmappedMetadatasDTO, UnkownMetadatasDTO> unknownAndUnmapped) {
        
        int totalUnknownCount = unknownAndUnmapped.getRight().getUnknown().stream().mapToInt(r -> r.getCount()).sum();
        int totalUnmappedCount = unknownAndUnmapped.getLeft().getUnmapped().stream().mapToInt(r -> r.getCount()).sum();

        long totalFieldsOccurrences = Long.parseLong(statistics.get(StatisticsVocabulary.METADATA_STATISTICS).stream()
            .filter(s -> s.getIdentifier().equals(StatisticsVocabulary.METADATA_STATISTICS_TOTAL_FIELDS_OCCURRENCES_NOT_IGNORED.name()))
            .findFirst()
            .get().getValue());

        // percent of treated fields
        Statistics percentOfTreatedFields = new Statistics.Builder()
            .type(StatisticsVocabulary.METADATA_STATISTICS)
            .title("Composition")
            .name("Percent of treated fields (ignoring fields marked as ignorable in the metadatas)")
            .description("Percent of treated fields (ignoring fields marked as ignorable in the metadatas)")
            .value(String.valueOf(((totalFieldsOccurrences - (totalUnknownCount + totalUnmappedCount)) * 100) / totalFieldsOccurrences)+"%")
            .identifier(StatisticsVocabulary.METADATA_STATISTICS_PERCENT_FIELDS_OCCURRENCES.name())
            .build();
        
        statistics.get(StatisticsVocabulary.METADATA_STATISTICS).add(percentOfTreatedFields);
                
    }
}
