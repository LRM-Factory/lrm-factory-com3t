package com.senolys.com3t.service;

import com.senolys.com3t.migration.model.out.MigrationEntity;
import com.senolys.com3t.migration.process.*;
import com.senolys.com3t.model.enums.EntityType;
import com.senolys.com3t.service.util.SentenceVectorization;
import com.senolys.com3t.storage.elastic.ElasticEquivalence;
import com.senolys.com3t.storage.s3.S3StorageService;
import org.apache.commons.math3.util.Pair;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.UnsupportedEncodingException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class DeduplicationService {


	@Autowired
	private S3StorageService s3StorageService;

	@Autowired
	private EquivalenceStorageService equivalenceStorageService;

	@Autowired
	private ModelObjectStorageService modelObjectStorageService;
	@Value("${com3t.sentence.embedding.modelpath}")
	private String sentenceEmbeddingModel;

	private static final Logger logger = LoggerFactory.getLogger(DeduplicationService.class);


	/**
	 * Perform the deduplication of the project, for the specified entity to deduplicate
	 * @param projectId the project id
	 * @param entityType the type of entities to deduplicate EXCEPT {@link EntityType#ALL}
	 */
	public void deduplicate(String projectId, EntityType entityType){
		assert entityType != EntityType.ALL;
		equivalenceStorageService.deleteEquivalences(projectId, entityType);

		logger.info(String.format("[COM3T] deduplicating %s entities", entityType.name()));

		Normalizer normalizer = getNormalizer(entityType);
		String blockingKey = normalizer.getBlockingAttributes().getFirst();

		List<List<String>> clusters = getMigrationEntitiesAsClusters(projectId, entityType, blockingKey);
		Map<String, String> equivalences = new HashMap<>();

		for (int i = 0; i < clusters.size(); i++) {
			List<String> cluster = clusters.get(i);
			logger.info(String.format("[COM3T] deduplicating cluster %d/%d of %s entities ", i+1, clusters.size(), entityType.name()));
			List<MigrationEntity> entities = modelObjectStorageService.findAllByIds(cluster);
			logger.info(String.format("[COM3T] Deduplication of %d entities", entities.size()));
			Map<String, String> equivalencesOfCluster = findEquivalences(entities, entityType);
			equivalences.putAll(equivalencesOfCluster);
		}
		saveEquivalences(projectId, equivalences, entityType.name());
	}

	/**
	 * Save equivalences in database
	 * @param projectId the projectId to save it under
	 * @param equivalences a map of pairs of entity ids (from entity to equivalent entity)
	 */
	private void saveEquivalences(String projectId, Map<String, String> equivalences, String type){
		List<ElasticEquivalence> list = equivalences.entrySet().stream()
				.map(it -> new ElasticEquivalence(projectId, it.getKey(), it.getValue(), type))
				.toList();
		equivalenceStorageService.saveEquivalences(list);
	}

	/**
	 *
	 * @param projectId
	 * @param entityType
	 * @param blockingKey
	 * @return
	 */
	private List<List<String>> getMigrationEntitiesAsClusters(String projectId, EntityType entityType, String blockingKey) {

		List<Pair<String, String>> entityPairs = modelObjectStorageService.getIdBlockingKeyPairs(projectId, entityType.name(), blockingKey);

		logger.info("[COM3T] Strings to vectorize : "+entityPairs.size());
		long start = System.currentTimeMillis();
		if(!entityPairs.isEmpty()){
			double[][] embeddings = createSentenceEmbeddings(entityPairs);
			List<Pair<String, double[]>> embeddedPairs = new ArrayList<>();
			for (int i = 0; i < embeddings.length; i++) {
				embeddedPairs.add(new Pair<>(entityPairs.get(i).getFirst(), embeddings[i]));
			}

			long end = System.currentTimeMillis();
			logger.info("[COM3T] Vectorisation of strings (millis) : "+(end - start));

			int k = (int) Math.ceil(embeddings.length/5000.0);

			start = System.currentTimeMillis();
			List<List<String>> cluster = KMeansClusterer.cluster(embeddedPairs, k);
			end = System.currentTimeMillis();
			logger.info("[COM3T] Clusterisation of strings (millis) : "+(end - start));
			return cluster;
		}
		return new ArrayList<>(new ArrayList<>());
	}


	private Normalizer getNormalizer(EntityType entityType) {
		return switch (entityType) {
			case PLACE -> new PlaceNormalization();
			case AGENT -> new AgentNormalization();
			case WORK -> new WorkNormalization();
			default -> new WorkNormalization();
		};
	}

	/**
	 * Create sentence embeddings
	 * Returns in the same order, the newly created embeddings
	 * @param entityPairs
	 * @return
	 */
	private double[][] createSentenceEmbeddings(List<Pair<String, String>> entityPairs){

		String[] blockingKeyValues = entityPairs.stream()
				.map(Pair::getSecond).toList()
				.toArray(new String[entityPairs.size()]);

		SentenceVectorization sv = new SentenceVectorization(sentenceEmbeddingModel);
		try {
			double[][] embed = sv.embed(blockingKeyValues);
			sv.close();
			return embed;
		} catch (UnsupportedEncodingException e) {
			throw new RuntimeException(e);
		}
	}


	/**
	 * Depending on the entityType, apply the deduplication to the given data
	 * @param entities the migration entities to deduplicate
	 * @param entityType the type of entities to deduplicate
	 * @return a map of pairs of entity ids (from entity to equivalent entity)
	 */
	private Map<String, String> findEquivalences(List<MigrationEntity> entities, EntityType entityType) {
		logger.info(String.format("Deduplication of %s...", entityType));
		List<GroupOfEquivalence> eq = new ArrayList<>();

		if(entityType == EntityType.PLACE || entityType == EntityType.ALL){
			eq.addAll(new PlaceNormalization().normalize(entities));
		}

		if(entityType == EntityType.AGENT || entityType == EntityType.ALL){
			eq.addAll(new AgentNormalization().normalize(entities));
		}

		if(entityType == EntityType.WORK || entityType == EntityType.ALL){
			eq.addAll(new WorkNormalization().normalize(entities));
		}
		return createMapOfEquivalences(eq);
	}

	/**
	 * Create the map of equivalences (flatten the result of normalization)
	 * @param groupOfEquivalences the result of normalization
	 * @return a map of pairs of entity ids (from entity to equivalent entity)
	 */
	private Map<String, String> createMapOfEquivalences(List<GroupOfEquivalence> groupOfEquivalences){
		Map<String, String> equivalences = new ConcurrentHashMap<>();
		groupOfEquivalences.forEach((group) ->
				group.getIdentifiers().forEach(id ->
						equivalences.put(id, group.getUniqueIdentifier())));
		return equivalences;
	}
}
