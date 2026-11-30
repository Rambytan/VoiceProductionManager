
package com.vpm.controller;

import com.vpm.dto.CharacterRequest;
import com.vpm.dto.CharacterResponse;
import com.vpm.service.CharacterService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/characters")
public class CharacterController {

    private final CharacterService characterService;

    public CharacterController(CharacterService characterService) {
        this.characterService = characterService;
    }

    @GetMapping
    public List<CharacterResponse> getAllCharacters() {
        return characterService.getAllCharacters();
    }

    @GetMapping("/{id}")
    public CharacterResponse getCharacterById(@PathVariable Long id) {
        return characterService.getCharacterById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CharacterResponse createCharacter(
            @Valid @RequestBody CharacterRequest request) {
        return characterService.createCharacter(request);
    }

    @PutMapping("/{id}")
    public CharacterResponse updateCharacter(
            @PathVariable Long id,
            @Valid @RequestBody CharacterRequest request) {
        return characterService.updateCharacter(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteCharacter(@PathVariable Long id) {
        characterService.deleteCharacter(id);
    }
}
