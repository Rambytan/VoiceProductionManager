
package com.vpm.dto;

public class CharacterResponse {

    private Long id;
    private String name;
    private String description;
    private Long projectId;

    public CharacterResponse(Long id, String name,
                             String description, Long projectId) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.projectId = projectId;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public Long getProjectId() {
        return projectId;
    }
}
