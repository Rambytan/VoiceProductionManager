
package com.vpm.controller;

import com.vpm.dto.RecordingRequest;
import com.vpm.dto.RecordingResponse;
import com.vpm.dto.RecordingReviewRequest;
import com.vpm.service.RecordingService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/recordings")
public class RecordingController {

    private final RecordingService recordingService;

    public RecordingController(RecordingService recordingService) {
        this.recordingService = recordingService;
    }

    @GetMapping
    public List<RecordingResponse> getAllRecordings() {
        return recordingService.getAllRecordings();
    }

    @GetMapping("/{id}")
    public RecordingResponse getRecordingById(@PathVariable Long id) {
        return recordingService.getRecordingById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RecordingResponse createRecording(
            @Valid @RequestBody RecordingRequest request) {
        return recordingService.createRecording(request);
    }

    @PutMapping("/{id}")
    public RecordingResponse updateRecording(
            @PathVariable Long id,
            @Valid @RequestBody RecordingRequest request) {
        return recordingService.updateRecording(id, request);
    }

    @PatchMapping("/{id}/review")
    public RecordingResponse reviewRecording(
            @PathVariable Long id,
            @Valid @RequestBody RecordingReviewRequest request) {
        return recordingService.reviewRecording(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteRecording(@PathVariable Long id) {
        recordingService.deleteRecording(id);
    }
}
