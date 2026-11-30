
package com.vpm.controller;

import com.vpm.dto.ActorRequest;
import com.vpm.dto.ActorResponse;
import com.vpm.service.ActorService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/actors")
public class ActorController {

    private final ActorService actorService;

    public ActorController(ActorService actorService) {
        this.actorService = actorService;
    }

    @GetMapping
    public List<ActorResponse> getAllActors() {
        return actorService.getAllActors();
    }

    @GetMapping("/{id}")
    public ActorResponse getActorById(@PathVariable Long id) {
        return actorService.getActorById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ActorResponse createActor(
            @Valid @RequestBody ActorRequest request) {
        return actorService.createActor(request);
    }

    @PutMapping("/{id}")
    public ActorResponse updateActor(
            @PathVariable Long id,
            @Valid @RequestBody ActorRequest request) {
        return actorService.updateActor(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteActor(@PathVariable Long id) {
        actorService.deleteActor(id);
    }
}
