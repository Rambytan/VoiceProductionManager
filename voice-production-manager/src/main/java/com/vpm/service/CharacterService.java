
package com.vpm.service;

import com.vpm.dto.CharacterRequest;
import com.vpm.dto.CharacterResponse;
import com.vpm.entity.GameCharacter;
import com.vpm.entity.Project;
import com.vpm.repository.CharacterRepository;
import com.vpm.repository.ProjectRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class CharacterService {

    private final CharacterRepository characterRepository;
    private final ProjectRepository projectRepository;

    public CharacterService(
            CharacterRepository characterRepository,
            ProjectRepository projectRepository) {
        this.characterRepository = characterRepository;
        this.projectRepository = projectRepository;
    }

    public List<CharacterResponse> getAllCharacters() {
        return characterRepository.findAll()
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    public CharacterResponse getCharacterById(Long id) {
        GameCharacter character = findCharacter(id);
        return convertToResponse(character);
    }

    @Transactional
    public CharacterResponse createCharacter(CharacterRequest request) {
        Project project = findProject(request.getProjectId());

        GameCharacter character = new GameCharacter();
        character.setName(request.getName());
        character.setDescription(request.getDescription());
        character.setProject(project);

        GameCharacter savedCharacter =
                characterRepository.save(character);

        return convertToResponse(savedCharacter);
    }

    @Transactional
    public CharacterResponse updateCharacter(
            Long id, CharacterRequest request) {

        GameCharacter character = findCharacter(id);
        Project project = findProject(request.getProjectId());

        character.setName(request.getName());
        character.setDescription(request.getDescription());
        character.setProject(project);

        GameCharacter updatedCharacter =
                characterRepository.save(character);

        return convertToResponse(updatedCharacter);
    }

    @Transactional
    public void deleteCharacter(Long id) {
        GameCharacter character = findCharacter(id);
        characterRepository.delete(character);
    }

    private GameCharacter findCharacter(Long id) {
        return characterRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Персонаж с ID " + id + " не найден"
                ));
    }

    private Project findProject(Long id) {
        return projectRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Проект с ID " + id + " не найден"
                ));
    }

    private CharacterResponse convertToResponse(
            GameCharacter character) {

        return new CharacterResponse(
                character.getId(),
                character.getName(),
                character.getDescription(),
                character.getProject().getId()
        );
    }
}
