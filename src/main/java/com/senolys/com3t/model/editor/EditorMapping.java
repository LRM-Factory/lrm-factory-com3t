package com.senolys.com3t.model.editor;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({
    "identifier",
    "modelCase",
    "reference",
    "view",
    "object"
})
public class EditorMapping {

    @JsonProperty("identifier")
    private String identifier;
    @JsonProperty("modelCase")
    private EditorModelCase modelCase;
    @JsonProperty("reference")
    private String reference;
    @JsonProperty("view")
    private EditorView view;
    @JsonProperty("object")
    private EditorSemanticObject object;

    @JsonProperty("identifier")
    public String getIdentifier() {
        return identifier;
    }

    @JsonProperty("identifier")
    public void setIdentifier(String identifier) {
        this.identifier = identifier;
    }

    @JsonProperty("modelCase")
    public EditorModelCase getModelCase() {
        return modelCase;
    }

    @JsonProperty("modelCase")
    public void setModelCase(EditorModelCase modelCase) {
        this.modelCase = modelCase;
    }

    @JsonProperty("reference")
    public String getReference() {
        return reference;
    }

    @JsonProperty("reference")
    public void setReference(String reference) {
        this.reference = reference;
    }

    @JsonProperty("view")
    public EditorView getView() {
        return view;
    }

    @JsonProperty("view")
    public void setView(EditorView view) {
        this.view = view;
    }

    @JsonProperty("object")
    public EditorSemanticObject getObject() {
        return object;
    }

    @JsonProperty("object")
    public void setObject(EditorSemanticObject object) {
        this.object = object;
    }

}
