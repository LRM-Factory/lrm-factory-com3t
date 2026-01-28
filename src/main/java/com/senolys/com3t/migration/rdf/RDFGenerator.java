package com.senolys.com3t.migration.rdf;

import com.senolys.com3t.migration.model.out.OntologyVocabulary;
import com.senolys.com3t.storage.elastic.ElasticEntity;
import com.senolys.com3t.storage.elastic.Property;
import org.apache.commons.lang3.StringUtils;
import org.apache.jena.rdf.model.Model;
import org.apache.jena.rdf.model.Resource;
import org.apache.jena.rdf.model.ResourceFactory;
import org.apache.jena.vocabulary.DC;
import org.apache.jena.vocabulary.RDF;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.MalformedURLException;
import java.net.URISyntaxException;
import java.net.URL;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class RDFGenerator {

    private static final Logger logger = LoggerFactory.getLogger(RDFGenerator.class);

    private static final Set<String> OVERRIDABLE_ENTITY_TYPES = Set.of(
            OntologyVocabulary.WORK.name(),
            OntologyVocabulary.MANIFESTATION.name(),
            OntologyVocabulary.EXPRESSION.name(),
            OntologyVocabulary.AGENT.name(),
            OntologyVocabulary.NOMEN.name()
    );
    private final Map<String, String> uriMapping = new ConcurrentHashMap<>();

    public void generateRDFEntities(final Model model, final Collection<ElasticEntity> ents, final String baseURI) {
        Map<String, org.apache.jena.rdf.model.Property> propsRepository = new HashMap<>();// For saved literal properties
        Map<String, Resource> resPropRepository = new HashMap<>(); // for saved resources properties

        for (final ElasticEntity entity : ents) {
            String uri = extractURI(entity);

            if (isValidURL(uri)) {
                if (isOverridable(entity, baseURI)) {
                    uri = uriMapping.getOrDefault(uri, uri);
                }
                logger.debug("- Build resource with uri: {}", uri);

                Resource resourceEntity = getOrCreateResource(model, uri);

                if (resourceEntity.listProperties().toList().isEmpty()) {
                    addBasicProperties(model, entity, resourceEntity);
                    processEntityAttributes(model, entity, resourceEntity, propsRepository, resPropRepository);
                    processEntityRelationships(model, entity, resourceEntity, propsRepository);
                }
            } else {
                logger.info("Not a valid uri for Entity: {} ", entity);
            }
        }
    }

    public void cacheMappingURI(final Collection<ElasticEntity> ents, final String baseURI) {
        if (StringUtils.isNotBlank(baseURI) && isValidURL(baseURI)) {
            for (final ElasticEntity entity : ents) {
                String uri = extractURI(entity);
                if (isValidURL(uri) && isOverridable(entity, baseURI)) {
                    String newURI = overrideURI(uri, baseURI);
                    uriMapping.put(uri, newURI);
                }
            }
        }
    }

    /**
     * Determines whether an entity's URI can be overridden with a new base URI.
     * <p>
     * An entity is considered overridable if it belongs to one of the core ontology
     * vocabulary types (WORK, MANIFESTATION, EXPRESSION, or AGENT) and a valid
     * base URI is provided for the override operation.
     *
     * @param entity  the ElasticEntity to check for overridability
     * @param baseURI the base URI that would be used for overriding, must not be empty or null
     * @return true if the entity type is one of the supported vocabulary types and baseURI is not empty, false otherwise
     */
    private static boolean isOverridable(final ElasticEntity entity, final String baseURI) {
        return OVERRIDABLE_ENTITY_TYPES.contains(entity.getType()) && !StringUtils.isEmpty(baseURI);
    }

    private static @NotNull String extractURI(ElasticEntity entity) {
        String uri = "";

        if (!entity.getIdentifier().contains("#")) {
            if (entity.getIdentifier().startsWith("http")) {
                uri = entity.getIdentifier();
            } else {
                uri = entity.getUri() + "#" + entity.getIdentifier();
            }
        } else {
            uri = entity.getIdentifier();
        }
        return uri;
    }

    /**
     * Replaces the domain portion of a given URI with a new base URI while preserving
     * the path, query parameters, and fragment components of the original URI.
     * <p>
     * This method constructs a new URI by combining the provided base URI with the
     * path, query, and fragment components extracted from the original URI. It handles
     * proper URL path concatenation by managing trailing and leading slashes appropriately.
     * If the URI cannot be parsed or the base URI is blank, the original URI is returned unchanged.
     *
     * @param uri     the original URI whose domain should be replaced, must be a valid HTTP URL
     * @param baseURI the new base URI to use as the domain replacement, assumed to be pre-validated
     * @return a new URI string with the domain replaced by baseURI, or the original URI if
     * replacement fails or conditions are not met
     */
    private static @NotNull String overrideURI(final String uri, final String baseURI) {
        // Replace domain with baseURI if baseURI is provided and uri starts with http
        if (StringUtils.isNotBlank(baseURI) && uri.startsWith("http")) {
            try {
                URL originalUrl = new URL(uri);
                String path = originalUrl.getPath();
                String query = originalUrl.getQuery();
                String fragment = originalUrl.getRef();

                // Build the new URL with baseURI as the base
                StringBuilder newUri = new StringBuilder(baseURI);

                if (StringUtils.isNotBlank(path)) {
                    if (!baseURI.endsWith("/") && !path.startsWith("/")) {
                        newUri.append("/");
                    } else if (baseURI.endsWith("/") && path.startsWith("/")) {
                        newUri.append(path.substring(1));
                    } else {
                        newUri.append(path);
                    }
                }

                if (query != null) {
                    newUri.append("?").append(query);
                }

                if (fragment != null) {
                    newUri.append("#").append(fragment);
                }

                return newUri.toString();
            } catch (MalformedURLException e) {
                logger.warn("Failed to modify URL with baseURI: {} ", e.getMessage());
            }

        }
        return uri;
    }

    private static boolean isValidURL(final String pUrl) {

        URL u = null;
        try {
            u = new URL(pUrl);
        } catch (final MalformedURLException e) {
            return false;
        }
        try {
            u.toURI();
        } catch (final URISyntaxException e) {
            return false;
        }
        return true;
    }

    private Resource getOrCreateResource(Model model, String uri) {
        Resource resourceEntity = ResourceFactory.createResource(uri);
        if (!model.containsResource(resourceEntity)) {
            return model.createResource(uri);
        } else {
            return model.getResource(uri);
        }
    }

    private void addBasicProperties(Model model, ElasticEntity entity, Resource resourceEntity) {
        resourceEntity.addProperty(RDF.type, model.createResource(entity.getUri()));
        resourceEntity.addLiteral(DC.identifier, entity.getIdentifier());
    }

    private void processEntityAttributes(Model model, ElasticEntity entity, Resource resourceEntity,
                                         Map<String, org.apache.jena.rdf.model.Property> propsRepository,
                                         Map<String, Resource> resPropRepository) {
        for (final Property p : entity.getAttributes()) {
            org.apache.jena.rdf.model.Property prop = propsRepository.get(p.getUri());

            logger.debug("  - Build property with uri: {}", p.getUri());
            if (prop == null) {
                // Not known as a property
                prop = model.createProperty(p.getUri());
                propsRepository.put(p.getUri(), prop);
                processAttributeValue(model, resourceEntity, prop, p, resPropRepository);
            } else {
                // The property is already known
                resourceEntity.addProperty(prop, p.getValue());
            }
        }
    }

    private void processAttributeValue(Model model, Resource resourceEntity,
                                       org.apache.jena.rdf.model.Property prop,
                                       Property p, Map<String, Resource> resPropRepository) {
        Resource resProp = resPropRepository.get(p.getValue());
        if (resProp == null) {
            // Not known as a Resource Property
            if (isValidURL(p.getValue())) {

                // If the property contains a URL as a value
                resProp = model.createResource(p.getValue());
                resourceEntity.addProperty(prop, resProp);
                resPropRepository.put(p.getValue(), resProp);
            } else {
                // If the property contains a literal
                resourceEntity.addProperty(prop, p.getValue());
            }
        } else {
            // The value is known as a Resource Property
            resourceEntity.addProperty(prop, resProp);
        }
    }

    private void processEntityRelationships(Model model, ElasticEntity entity, Resource resourceEntity,
                                            Map<String, org.apache.jena.rdf.model.Property> propsRepository) {
        for (final Property p : entity.getRelationships()) {
            org.apache.jena.rdf.model.Property prop = getOrCreateRelationshipProperty(model, p, propsRepository);
            Resource dest = getOrCreateDestinationResource(model, p);
            resourceEntity.addProperty(prop, dest);
        }
    }

    private org.apache.jena.rdf.model.Property getOrCreateRelationshipProperty(Model model, Property p,
                                                                               Map<String, org.apache.jena.rdf.model.Property> propsRepository) {
        String uri = p.getUri();
        org.apache.jena.rdf.model.Property prop = propsRepository.get(uri);
        if (prop == null) {
            logger.debug("  - Build relationship property with uri: {}", uri);
            prop = model.createProperty(uri);
        }
        return prop;
    }

    private Resource getOrCreateDestinationResource(Model model, Property p) {
        String uri = uriMapping.getOrDefault(p.getValue(), p.getValue());
        Resource dest = ResourceFactory.createResource(uri);
        if (!model.containsResource(dest)) {
            logger.debug("  - Build relationship DEST with uri: {} and dest: {}", p.getUri(), uri);
            return model.createResource(uri);
        } else {
            return model.getResource(uri);
        }
    }
}
