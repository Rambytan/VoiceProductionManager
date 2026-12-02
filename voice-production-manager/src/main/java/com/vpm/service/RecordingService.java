
package com.vpm.service;

import com.vpm.dto.RecordingRequest;
import com.vpm.dto.RecordingResponse;
import com.vpm.dto.RecordingReviewRequest;
import com.vpm.entity.DialogueLine;
import com.vpm.entity.Recording;
import com.vpm.entity.RecordingStatus;
import com.vpm.entity.Task;
import com.vpm.entity.TaskStatus;
import com.vpm.repository.DialogueLineRepository;
import com.vpm.repository.RecordingRepository;
import com.vpm.repository.TaskRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class RecordingService {

    private final RecordingRepository recordingRepository;
    private final TaskRepository taskRepository;
    private final DialogueLineRepository dialogueLineRepository;

    public RecordingService(
            RecordingRepository recordingRepository,
            TaskRepository taskRepository,
            DialogueLineRepository dialogueLineRepository) {
        this.recordingRepository = recordingRepository;
        this.taskRepository = taskRepository;
        this.dialogueLineRepository = dialogueLineRepository;
    }

    @Transactional(readOnly = true)
    public List<RecordingResponse> getAllRecordings() {
        return recordingRepository.findAll()
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public RecordingResponse getRecordingById(Long id) {
        return convertToResponse(findRecording(id));
    }

    @Transactional
    public RecordingResponse createRecording(RecordingRequest request) {
        Task task = findTask(request.getTaskId());
        DialogueLine line = findDialogueLine(request.getDialogueLineId());

        if (!task.getDialogueLines().contains(line)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Указанная реплика не входит в это задание"
            );
        }

        Recording recording = new Recording();
        recording.setTask(task);
        recording.setDialogueLine(line);
        recording.setTakeNumber(request.getTakeNumber());
        recording.setDurationSeconds(request.getDurationSeconds());
        recording.setNotes(request.getNotes());
        if (request.getStatus() != null) {
            recording.setStatus(request.getStatus());
        }
        recording.setStatus(RecordingStatus.RECORDED);
        recording.setRecordedAt(LocalDateTime.now());

        task.setStatus(TaskStatus.ON_REVIEW);
        taskRepository.save(task);

        return convertToResponse(recordingRepository.save(recording));
    }


    @Transactional
    public RecordingResponse updateRecording(
            Long id, RecordingRequest request) {

        Recording recording = findRecording(id);
        Task task = findTask(request.getTaskId());
        DialogueLine line = findDialogueLine(request.getDialogueLineId());

        if (!task.getDialogueLines().contains(line)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Указанная реплика не входит в это задание"
            );
        }

        recording.setTask(task);
        recording.setDialogueLine(line);
        recording.setTakeNumber(request.getTakeNumber());
        recording.setDurationSeconds(request.getDurationSeconds());
        recording.setNotes(request.getNotes());

        if (request.getStatus() != null) {
            recording.setStatus(request.getStatus());
        }

        return convertToResponse(recordingRepository.save(recording));
    }


    @Transactional
    public RecordingResponse reviewRecording(
            Long id, RecordingReviewRequest request) {

        Recording recording = findRecording(id);
        recording.setStatus(request.getStatus());
        recording.setNotes(request.getNotes());

        Task task = recording.getTask();

        if (request.getStatus() == RecordingStatus.ACCEPTED) {
            task.setStatus(TaskStatus.ACCEPTED);
        } else if (request.getStatus() == RecordingStatus.REVISION_REQUIRED) {
            task.setStatus(TaskStatus.REVISION_REQUIRED);
        }

        taskRepository.save(task);

        return convertToResponse(recordingRepository.save(recording));
    }

    @Transactional
    public void deleteRecording(Long id) {
        recordingRepository.delete(findRecording(id));
    }

    private Recording findRecording(Long id) {
        return recordingRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Запись с ID " + id + " не найдена"
                ));
    }

    private Task findTask(Long id) {
        return taskRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Задание с ID " + id + " не найдено"
                ));
    }

    private DialogueLine findDialogueLine(Long id) {
        return dialogueLineRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Реплика с ID " + id + " не найдена"
                ));
    }

    private RecordingResponse convertToResponse(Recording recording) {
        return new RecordingResponse(
                recording.getId(),
                recording.getTask().getId(),
                recording.getDialogueLine().getId(),
                recording.getTakeNumber(),
                recording.getStatus(),
                recording.getRecordedAt(),
                recording.getDurationSeconds(),
                recording.getNotes()
        );
    }
}
