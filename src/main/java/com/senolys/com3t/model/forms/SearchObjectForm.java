package com.senolys.com3t.model.forms;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class SearchObjectForm {

    private String projectId;
    private String query;
    private Boolean strictMode = false;

    public SearchObjectForm(String projectId, String query) {
        this.projectId = projectId;
        this.query = query;
        this.strictMode = false;
    }

    public SearchObjectForm(String projectId, String query, Boolean strictMode) {
        this.projectId = projectId;
        this.query = query;
        this.strictMode = strictMode;
    }
}
