package com.senolys.com3t.model.editor;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({
    "metagroup",
    "value",
    "code"
})
public class EditorMetadataMapping {

    @JsonProperty("metagroup")
    private String metagroup;
    @JsonProperty("value")
    private String value;
    @JsonProperty("code")
    private String code;

    @JsonProperty("metagroup")
    public String getMetagroup() {
        return metagroup;
    }

    @JsonProperty("metagroup")
    public void setMetagroup(String metagroup) {
        this.metagroup = metagroup;
    }

    @JsonProperty("value")
    public String getValue() {
        return value;
    }

    @JsonProperty("value")
    public void setValue(String value) {
        this.value = value;
    }

    @JsonProperty("code")
    public String getCode() {
        return code;
    }

    @JsonProperty("code")
    public void setCode(String code) {
        this.code = code;
    }

}
