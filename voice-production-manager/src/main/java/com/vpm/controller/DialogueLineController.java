
package com.vpm.controller;

import com.vpm.dto.DialogueLineRequest;
import com.vpm.dto.DialogueLineResponse;
import com.vpm.service.DialogueLineService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/dialogue-lines")
public class DialogueLineController {

    private final DialogueLineService dialogueLineService;

    public DialogueLineController(DialogueLineService dialogueLineService) {
        this.dialogueLineService = dialogueLineService;
    }

    @GetMapping
    public List<DialogueLineResponse> getAllDialogueLines() {
        return dialogueLineService.getAllDialogueLines();
    }

    @GetMapping("/{id}")
    public DialogueLineResponse getDialogueLineById(
            @PathVariable Long id) {
        return dialogueLineService.getDialogueLineById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public DialogueLineResponse createDialogueLine(
            @Valid @RequestBody DialogueLineRequest request) {
        return dialogueLineService.createDialogueLine(request);
    }

    @PutMapping("/{id}")
    public DialogueLineResponse updateDialogueLine(
            @PathVariable Long id,
            @Valid @RequestBody DialogueLineRequest request) {
        return dialogueLineService.updateDialogueLine(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteDialogueLine(@PathVariable Long id) {
        dialogueLineService.deleteDialogueLine(id);
    }
}
