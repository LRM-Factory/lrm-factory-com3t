package com.senolys.com3t.model.editor;

import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({
    "metadata",
    "identifier",
    "functions"
})
public class EditorView {

    @JsonProperty("metadata")
    private EditorMetadata metadata;
    @JsonProperty("identifier")
    private String identifier;
    @JsonProperty("functions")
    private List<EditorFunction> functions = new ArrayList<EditorFunction>();

    @JsonProperty("metadata")
    public EditorMetadata getMetadata() {
        return metadata;
    }

    @JsonProperty("metadata")
    public void setMetadata(EditorMetadata metadata) {
        this.metadata = metadata;
    }

    @JsonProperty("identifier")
    public String getIdentifier() {
        return identifier;
    }

    @JsonProperty("identifier")
    public void setIdentifier(String identifier) {
        this.identifier = identifier;
    }

    @JsonProperty("functions")
    public List<EditorFunction> getFunctions() {
        return functions;
    }

    @JsonProperty("functions")
    public void setFunctions(List<EditorFunction> functions) {
        this.functions = functions;
    }

}
