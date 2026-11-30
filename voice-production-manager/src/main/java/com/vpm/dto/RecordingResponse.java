
package com.vpm.dto;

import com.vpm.entity.RecordingStatus;

import java.time.LocalDateTime;

public class RecordingResponse {

    private Long id;
    private Long taskId;
    private Long dialogueLineId;
    private Integer takeNumber;
    private RecordingStatus status;
    private LocalDateTime recordedAt;
    private Integer durationSeconds;
    private String notes;

    public RecordingResponse(
            Long id,
            Long taskId,
            Long dialogueLineId,
            Integer takeNumber,
            RecordingStatus status,
            LocalDateTime recordedAt,
            Integer durationSeconds,
            String notes) {
        this.id = id;
        this.taskId = taskId;
        this.dialogueLineId = dialogueLineId;
        this.takeNumber = takeNumber;
        this.status = status;
        this.recordedAt = recordedAt;
        this.durationSeconds = durationSeconds;
        this.notes = notes;
    }

    public Long getId() {
        return id;
    }

    public Long getTaskId() {
        return taskId;
    }

    public Long getDialogueLineId() {
        return dialogueLineId;
    }

    public Integer getTakeNumber() {
        return takeNumber;
    }

    public RecordingStatus getStatus() {
        return status;
    }

    public LocalDateTime getRecordedAt() {
        return recordedAt;
    }

    public Integer getDurationSeconds() {
        return durationSeconds;
    }

    public String getNotes() {
        return notes;
    }
}
