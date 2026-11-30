
package com.vpm.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class DialogueLineRequest {

    @Size(max = 50, message = "Код не должен превышать 50 символов")
    private String code;

    @NotBlank(message = "Текст реплики обязателен")
    private String text;

    private int sortOrder;

    @NotNull(message = "Необходимо указать ID персонажа")
    private Long characterId;

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public int getSortOrder() {
        return sortOrder;
    }

    public void setSortOrder(int sortOrder) {
        this.sortOrder = sortOrder;
    }

    public Long getCharacterId() {
        return characterId;
    }

    public void setCharacterId(Long characterId) {
        this.characterId = characterId;
    }
}
