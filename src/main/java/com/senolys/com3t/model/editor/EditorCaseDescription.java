package com.senolys.com3t.model.editor;

import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({
    "views",
    "mappings",
    "conditions"
})

public class EditorCaseDescription {

    @JsonProperty("views")
    private List<EditorView> views = new ArrayList<EditorView>();
    @JsonProperty("mappings")
    private List<EditorMapping> mappings = new ArrayList<EditorMapping>();
    @JsonProperty("conditions")
    private List<EditorCondition> conditions = new ArrayList<EditorCondition>();

    @JsonProperty("views")
    public List<EditorView> getViews() {
        return views;
    }

    @JsonProperty("views")
    public void setViews(List<EditorView> views) {
        this.views = views;
    }

    @JsonProperty("mappings")
    public List<EditorMapping> getMappings() {
        return mappings;
    }

    @JsonProperty("mappings")
    public void setMappings(List<EditorMapping> mappings) {
        this.mappings = mappings;
    }

    @JsonProperty("conditions")
    public List<EditorCondition> getConditions() {
        return conditions;
    }

    @JsonProperty("conditions")
    public void setConditions(List<EditorCondition> conditions) {
        this.conditions = conditions;
    }

}
