
package com.vpm.service;

import com.vpm.dto.TaskRequest;
import com.vpm.dto.TaskResponse;
import com.vpm.entity.Actor;
import com.vpm.entity.DialogueLine;
import com.vpm.entity.Task;
import com.vpm.entity.TaskStatus;
import com.vpm.repository.ActorRepository;
import com.vpm.repository.DialogueLineRepository;
import com.vpm.repository.TaskRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class TaskService {

    private final TaskRepository taskRepository;
    private final ActorRepository actorRepository;
    private final DialogueLineRepository dialogueLineRepository;

    public TaskService(
            TaskRepository taskRepository,
            ActorRepository actorRepository,
            DialogueLineRepository dialogueLineRepository) {
        this.taskRepository = taskRepository;
        this.actorRepository = actorRepository;
        this.dialogueLineRepository = dialogueLineRepository;
    }

    @Transactional(readOnly = true)
    public List<TaskResponse> getAllTasks() {
        return taskRepository.findAll()
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public TaskResponse getTaskById(Long id) {
        return convertToResponse(findTask(id));
    }

    @Transactional
    public TaskResponse createTask(TaskRequest request) {
        Task task = new Task();

        task.setTitle(request.getTitle());
        task.setDescription(request.getDescription());
        task.setDueDate(request.getDueDate());
        task.setCreatedAt(LocalDateTime.now());

        if (request.getActorId() != null) {
            Actor actor = findActor(request.getActorId());
            task.setActor(actor);
            task.setStatus(TaskStatus.ASSIGNED);
        } else {
            task.setStatus(TaskStatus.CREATED);
        }

        task.setDialogueLines(findDialogueLines(
                request.getDialogueLineIds()
        ));

        return convertToResponse(taskRepository.save(task));
    }

    @Transactional
    public TaskResponse updateTask(Long id, TaskRequest request) {
        Task task = findTask(id);

        task.setTitle(request.getTitle());
        task.setDescription(request.getDescription());
        task.setDueDate(request.getDueDate());

        if (request.getActorId() != null) {
            task.setActor(findActor(request.getActorId()));
        } else {
            task.setActor(null);
        }

        if (request.getStatus() != null) {
            task.setStatus(request.getStatus());
        } else if (task.getActor() != null
                && task.getStatus() == TaskStatus.CREATED) {
            task.setStatus(TaskStatus.ASSIGNED);
        }

        task.setDialogueLines(findDialogueLines(
                request.getDialogueLineIds()
        ));

        return convertToResponse(taskRepository.save(task));
    }

    @Transactional
    public TaskResponse updateTaskStatus(Long id, TaskStatus status) {
        Task task = findTask(id);
        task.setStatus(status);

        return convertToResponse(taskRepository.save(task));
    }

    @Transactional
    public void deleteTask(Long id) {
        taskRepository.delete(findTask(id));
    }

    private Task findTask(Long id) {
        return taskRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Задание с ID " + id + " не найдено"
                ));
    }

    private Actor findActor(Long id) {
        return actorRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Актёр с ID " + id + " не найден"
                ));
    }


    private Set<DialogueLine> findDialogueLines(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return new java.util.HashSet<>();
        }

        List<DialogueLine> lines = dialogueLineRepository.findAllById(ids);

        if (lines.size() != ids.stream().distinct().count()) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Одна или несколько диалоговых реплик не найдены"
            );
        }

        return lines.stream().collect(Collectors.toSet());
    }


    private TaskResponse convertToResponse(Task task) {
        Long actorId = task.getActor() == null
                ? null
                : task.getActor().getId();

        List<Long> dialogueLineIds = task.getDialogueLines()
                .stream()
                .map(DialogueLine::getId)
                .toList();

        return new TaskResponse(
                task.getId(),
                task.getTitle(),
                task.getDescription(),
                actorId,
                task.getStatus(),
                task.getDueDate(),
                task.getCreatedAt(),
                dialogueLineIds
        );
    }
}
