
package com.vpm.dto;

import com.vpm.entity.TaskStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.List;

public class TaskRequest {

    @NotBlank(message = "Название задания обязательно")
    @Size(max = 200, message = "Название не должно превышать 200 символов")
    private String title;

    private String description;

    private Long actorId;

    private TaskStatus status;

    private LocalDate dueDate;

    private List<Long> dialogueLineIds;

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Long getActorId() {
        return actorId;
    }

    public void setActorId(Long actorId) {
        this.actorId = actorId;
    }

    public TaskStatus getStatus() {
        return status;
    }

    public void setStatus(TaskStatus status) {
        this.status = status;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }

    public List<Long> getDialogueLineIds() {
        return dialogueLineIds;
    }

    public void setDialogueLineIds(List<Long> dialogueLineIds) {
        this.dialogueLineIds = dialogueLineIds;
    }
}
