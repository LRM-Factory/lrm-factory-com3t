package com.senolys.com3t;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.senolys.com3t.container.AbstractContainerBaseTest;
import com.senolys.com3t.model.editor.EditorCaseBuilder;
import com.senolys.com3t.model.editor.EditorCaseDescription;
import com.senolys.com3t.model.editor.EditorCondition;
import com.senolys.com3t.model.editor.EditorConditionTest;
import com.senolys.com3t.model.editor.EditorMapping;
import com.senolys.com3t.model.editor.EditorMetadata;
import com.senolys.com3t.model.editor.EditorModelCase;
import com.senolys.com3t.model.editor.EditorOperator;
import com.senolys.com3t.model.editor.EditorRulesModel;
import com.senolys.com3t.model.editor.EditorSemanticObject;
import com.senolys.com3t.model.editor.EditorView;
import com.senolys.com3t.util.ElasticUtil;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.elasticsearch.core.ElasticsearchOperations;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class Com3tEditorTests extends AbstractContainerBaseTest {

    @Autowired
    private ElasticsearchOperations elasticsearchOperations;

    @BeforeEach
    public void beforeEach() {
        ElasticUtil.initMapping(elasticsearchOperations);
    }

    /**
     * Test to create a basic Thin model
     *
     * @throws JsonProcessingException
     */
    @Test
    @Order(1)
    void testBuildingARuleModelJson() throws JsonProcessingException {

        EditorRulesModel model = new EditorRulesModel();

        EditorCaseBuilder basePublicationCaseBuilder = new EditorCaseBuilder();
        basePublicationCaseBuilder.setReference("Publication");
        basePublicationCaseBuilder.setParent("root");

        EditorCaseDescription basePublicationCaseDescription = new EditorCaseDescription();

        // Add Basic TITLE_PROPER (200$a) view (not functions)
        EditorView basePublicationCaseViewTitleProperView = new EditorView();
        EditorMetadata basePublicationCaseViewMetadataTitleProper = new EditorMetadata();
        basePublicationCaseViewMetadataTitleProper.setMetagroup("PUBLICATION");
        basePublicationCaseViewMetadataTitleProper.setValue("TITLE_PROPER");
        basePublicationCaseViewMetadataTitleProper.setCode("200$a");
        basePublicationCaseViewTitleProperView.setMetadata(basePublicationCaseViewMetadataTitleProper);
        basePublicationCaseViewTitleProperView.setIdentifier("TITLE_PROPER");
        basePublicationCaseDescription.getViews().add(basePublicationCaseViewTitleProperView);

        EditorCondition basePublicationCondition = new EditorCondition();
        basePublicationCondition.setIdentifier("PublicationIFEXISTTITLE_PROPER85c606d2");
        basePublicationCondition.setGroup("738460e4-08a3-41c8-ba86-d2b903964e2f");

        EditorModelCase basePublicationCase = new EditorModelCase();
        basePublicationCase.setIdentifier("Publication");
        basePublicationCase.setUuid("5a23e444-fb99-42c9-876f-74db6447e80f");
        basePublicationCase.setType("SYSTEM");

        basePublicationCondition.setModelCase(basePublicationCase);
        basePublicationCondition.setView(basePublicationCaseViewTitleProperView);

        EditorOperator basePublicationConditionOperator = new EditorOperator();
        basePublicationConditionOperator.setIdentifier("IF");
        basePublicationConditionOperator.setName("IF");
        basePublicationCondition.setOperator(basePublicationConditionOperator);

        EditorConditionTest basePublicationConditionTest = new EditorConditionTest();
        basePublicationConditionTest.setIdentifier("EXISTS");
        basePublicationConditionTest.setName("EXISTS");
        basePublicationCondition.setTest(basePublicationConditionTest);

        basePublicationCaseDescription.getConditions().add(basePublicationCondition);

        // To create a Manifestation entity
        EditorMapping basePublicationEntityMapping = new EditorMapping();
        basePublicationEntityMapping.setIdentifier("PublicationTITLE_PROPERPublicationMANIFESTATION");
        basePublicationEntityMapping.setModelCase(basePublicationCase);
        basePublicationEntityMapping.setReference("Publication");
        basePublicationEntityMapping.setView(basePublicationCaseViewTitleProperView);

        EditorSemanticObject basePublicationManifestation = new EditorSemanticObject();
        basePublicationManifestation.setIdentifier("MANIFESTATION");
        basePublicationManifestation.setUri("http://rdaregistry.info/Elements/c/Manifestation");
        basePublicationManifestation.setAlternateUri("http://rdaregistry.info/Elements/c/C10007");
        basePublicationManifestation.setType("MANIFESTATION");
        basePublicationEntityMapping.setObject(basePublicationManifestation);

        // To add a title to that Manifestation

        EditorMapping basePublicationEntityTitleMapping = new EditorMapping();
        basePublicationEntityTitleMapping.setIdentifier("PublicationTITLE_PROPERPublicationtitle");
        basePublicationEntityTitleMapping.setModelCase(basePublicationCase);
        basePublicationEntityTitleMapping.setReference("Publication");
        basePublicationEntityTitleMapping.setView(basePublicationCaseViewTitleProperView);

        EditorSemanticObject basePublicationTitleOfTheManifestation = new EditorSemanticObject();
        basePublicationTitleOfTheManifestation.setIdentifier("title");
        basePublicationTitleOfTheManifestation.setUri("http://rdaregistry.info/Elements/m/title");
        basePublicationTitleOfTheManifestation.setAlternateUri("http://rdaregistry.info/Elements/m/P30134");
        basePublicationTitleOfTheManifestation.setType("title");
        basePublicationEntityTitleMapping.setObject(basePublicationManifestation);

        basePublicationCaseDescription.getMappings().add(basePublicationEntityMapping);
        basePublicationCaseDescription.getMappings().add(basePublicationEntityTitleMapping);

        basePublicationCaseBuilder.setBuilder(basePublicationCaseDescription);

        model.getBuilders().add(basePublicationCaseBuilder);

        ObjectMapper mapper = new ObjectMapper();
        String modelJson = mapper.writerWithDefaultPrettyPrinter().writeValueAsString(model);

        // Compte le nombre d'occurence de données clés dans modelJson.
        Assertions.assertEquals( 1, modelJson.split("\"builder\"").length - 1);
        Assertions.assertEquals( 14, modelJson.split("\"identifier\"").length - 1);
        Assertions.assertEquals( 2, modelJson.split("\"type\" : \"MANIFESTATION\"").length - 1);
    }


}
