
package com.vpm.dto;

import com.vpm.entity.RecordingStatus;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class RecordingRequest {

    @NotNull(message = "Необходимо указать ID задания")
    private Long taskId;

    @NotNull(message = "Необходимо указать ID реплики")
    private Long dialogueLineId;

    @NotNull(message = "Необходимо указать номер дубля")
    @Min(value = 1, message = "Номер дубля должен быть не меньше 1")
    private Integer takeNumber;

    @Min(value = 1, message = "Длительность должна быть положительной")
    private Integer durationSeconds;

    @Size(max = 2000, message = "Примечание слишком длинное")
    private String notes;

    private RecordingStatus status;

    public Long getTaskId() {
        return taskId;
    }

    public void setTaskId(Long taskId) {
        this.taskId = taskId;
    }

    public Long getDialogueLineId() {
        return dialogueLineId;
    }

    public void setDialogueLineId(Long dialogueLineId) {
        this.dialogueLineId = dialogueLineId;
    }

    public Integer getTakeNumber() {
        return takeNumber;
    }

    public void setTakeNumber(Integer takeNumber) {
        this.takeNumber = takeNumber;
    }

    public Integer getDurationSeconds() {
        return durationSeconds;
    }

    public void setDurationSeconds(Integer durationSeconds) {
        this.durationSeconds = durationSeconds;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public RecordingStatus getStatus() {
        return status;
    }

    public void setStatus(RecordingStatus status) {
        this.status = status;
    }
}
