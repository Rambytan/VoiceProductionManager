
package com.vpm.dto;

public class DialogueLineResponse {

    private Long id;
    private String code;
    private String text;
    private int sortOrder;
    private Long characterId;

    public DialogueLineResponse(Long id, String code, String text,
                                int sortOrder, Long characterId) {
        this.id = id;
        this.code = code;
        this.text = text;
        this.sortOrder = sortOrder;
        this.characterId = characterId;
    }

    public Long getId() {
        return id;
    }

    public String getCode() {
        return code;
    }

    public String getText() {
        return text;
    }

    public int getSortOrder() {
        return sortOrder;
    }

    public Long getCharacterId() {
        return characterId;
    }
}
