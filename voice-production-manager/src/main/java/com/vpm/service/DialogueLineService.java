
package com.vpm.service;

import com.vpm.dto.DialogueLineRequest;
import com.vpm.dto.DialogueLineResponse;
import com.vpm.entity.DialogueLine;
import com.vpm.entity.GameCharacter;
import com.vpm.repository.CharacterRepository;
import com.vpm.repository.DialogueLineRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class DialogueLineService {

    private final DialogueLineRepository dialogueLineRepository;
    private final CharacterRepository characterRepository;

    public DialogueLineService(
            DialogueLineRepository dialogueLineRepository,
            CharacterRepository characterRepository) {
        this.dialogueLineRepository = dialogueLineRepository;
        this.characterRepository = characterRepository;
    }

    public List<DialogueLineResponse> getAllDialogueLines() {
        return dialogueLineRepository.findAll()
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    public DialogueLineResponse getDialogueLineById(Long id) {
        return convertToResponse(findDialogueLine(id));
    }

    @Transactional
    public DialogueLineResponse createDialogueLine(
            DialogueLineRequest request) {

        GameCharacter character = findCharacter(request.getCharacterId());

        DialogueLine line = new DialogueLine();
        line.setCode(request.getCode());
        line.setText(request.getText());
        line.setSortOrder(request.getSortOrder());
        line.setCharacter(character);

        return convertToResponse(dialogueLineRepository.save(line));
    }

    @Transactional
    public DialogueLineResponse updateDialogueLine(
            Long id, DialogueLineRequest request) {

        DialogueLine line = findDialogueLine(id);
        GameCharacter character = findCharacter(request.getCharacterId());

        line.setCode(request.getCode());
        line.setText(request.getText());
        line.setSortOrder(request.getSortOrder());
        line.setCharacter(character);

        return convertToResponse(dialogueLineRepository.save(line));
    }

    @Transactional
    public void deleteDialogueLine(Long id) {
        dialogueLineRepository.delete(findDialogueLine(id));
    }

    private DialogueLine findDialogueLine(Long id) {
        return dialogueLineRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Реплика с ID " + id + " не найдена"
                ));
    }

    private GameCharacter findCharacter(Long id) {
        return characterRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Персонаж с ID " + id + " не найден"
                ));
    }

    private DialogueLineResponse convertToResponse(DialogueLine line) {
        return new DialogueLineResponse(
                line.getId(),
                line.getCode(),
                line.getText(),
                line.getSortOrder(),
                line.getCharacter().getId()
        );
    }
}
