
package com.vpm.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class CharacterRequest {

    @NotBlank(message = "Название персонажа обязательно")
    @Size(max = 150, message = "Название не должно превышать 150 символов")
    private String name;

    private String description;

    @NotNull(message = "Необходимо указать ID проекта")
    private Long projectId;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Long getProjectId() {
        return projectId;
    }

    public void setProjectId(Long projectId) {
        this.projectId = projectId;
    }
}
