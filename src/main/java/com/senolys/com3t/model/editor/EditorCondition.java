package com.senolys.com3t.model.editor;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({
    "identifier",
    "modelCase",
    "view",
    "operator",
    "test",
    "group"
})
public class EditorCondition {

    @JsonProperty("identifier")
    private String identifier;
    @JsonProperty("modelCase")
    private EditorModelCase modelCase;
    @JsonProperty("view")
    private EditorView view;
    @JsonProperty("operator")
    private EditorOperator operator;
    @JsonProperty("test")
    private EditorConditionTest test;
    @JsonProperty("group")
    private String group;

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

    @JsonProperty("view")
    public EditorView getView() {
        return view;
    }

    @JsonProperty("view")
    public void setView(EditorView view) {
        this.view = view;
    }

    @JsonProperty("operator")
    public EditorOperator getOperator() {
        return operator;
    }

    @JsonProperty("operator")
    public void setOperator(EditorOperator operator) {
        this.operator = operator;
    }

    @JsonProperty("test")
    public EditorConditionTest getTest() {
        return test;
    }

    @JsonProperty("test")
    public void setTest(EditorConditionTest test) {
        this.test = test;
    }

    @JsonProperty("group")
    public String getGroup() {
        return group;
    }

    @JsonProperty("group")
    public void setGroup(String group) {
        this.group = group;
    }

}
