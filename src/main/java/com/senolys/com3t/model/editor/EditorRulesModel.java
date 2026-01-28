package com.senolys.com3t.model.editor;

import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({
    "builders"
})
public class EditorRulesModel {

    @JsonProperty("builders")
    private List<EditorCaseBuilder> builders = new ArrayList<EditorCaseBuilder>();

    public static EditorRulesModel init() {
        EditorRulesModel erm = new EditorRulesModel();
        erm.addBuilder(EditorCaseBuilder.init());
        return erm;
    }

    public void addBuilder(EditorCaseBuilder builder) {
        builders.add(builder);
    }

    @JsonProperty("builders")
    public List<EditorCaseBuilder> getBuilders() {
        return builders;
    }

    @JsonProperty("builders")
    public void setBuilders(List<EditorCaseBuilder> builders) {
        this.builders = builders;
    }

}
