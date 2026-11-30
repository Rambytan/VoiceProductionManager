
package com.vpm.dto;

import com.vpm.entity.TaskStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public class TaskResponse {

    private Long id;
    private String title;
    private String description;
    private Long actorId;
    private TaskStatus status;
    private LocalDate dueDate;
    private LocalDateTime createdAt;
    private List<Long> dialogueLineIds;

    public TaskResponse(Long id, String title, String description,
                        Long actorId, TaskStatus status,
                        LocalDate dueDate, LocalDateTime createdAt,
                        List<Long> dialogueLineIds) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.actorId = actorId;
        this.status = status;
        this.dueDate = dueDate;
        this.createdAt = createdAt;
        this.dialogueLineIds = dialogueLineIds;
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public Long getActorId() {
        return actorId;
    }

    public TaskStatus getStatus() {
        return status;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public List<Long> getDialogueLineIds() {
        return dialogueLineIds;
    }
}
