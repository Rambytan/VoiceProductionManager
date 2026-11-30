
package com.vpm.dto;

import com.vpm.entity.RecordingStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class RecordingReviewRequest {

    @NotNull(message = "Необходимо указать результат проверки")
    private RecordingStatus status;

    @Size(max = 2000, message = "Примечание слишком длинное")
    private String notes;

    public RecordingStatus getStatus() {
        return status;
    }

    public void setStatus(RecordingStatus status) {
        this.status = status;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}
