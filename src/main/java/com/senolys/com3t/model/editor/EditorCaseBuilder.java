package com.senolys.com3t.model.editor;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({
    "reference",
    "parent",
    "builder"
})
public class EditorCaseBuilder {

    @JsonProperty("reference")
    private String reference = "untitled";
    @JsonProperty("parent")
    private String parent;
    @JsonProperty("builder")
    private EditorCaseDescription builder;

    public static EditorCaseBuilder init() {
        EditorCaseBuilder ecb = new EditorCaseBuilder();
        ecb.setParent("root");
        ecb.setReference("Root case");
        return ecb;
    }

    @JsonProperty("reference")
    public String getReference() {
        return reference;
    }

    @JsonProperty("reference")
    public void setReference(String reference) {
        this.reference = reference;
    }

    @JsonProperty("parent")
    public String getParent() {
        return parent;
    }

    @JsonProperty("parent")
    public void setParent(String parent) {
        this.parent = parent;
    }

    @JsonProperty("builder")
    public EditorCaseDescription getBuilder() {
        return builder;
    }

    @JsonProperty("builder")
    public void setBuilder(EditorCaseDescription builder) {
        this.builder = builder;
    }

    public void addBuilder(EditorCaseDescription builder) {
        this.builder = builder;
    }

}
