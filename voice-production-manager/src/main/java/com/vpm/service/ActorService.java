
package com.vpm.service;

import com.vpm.dto.ActorRequest;
import com.vpm.dto.ActorResponse;
import com.vpm.entity.Actor;
import com.vpm.repository.ActorRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ActorService {

    private final ActorRepository actorRepository;

    public ActorService(ActorRepository actorRepository) {
        this.actorRepository = actorRepository;
    }

    public List<ActorResponse> getAllActors() {
        return actorRepository.findAll()
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    public ActorResponse getActorById(Long id) {
        Actor actor = findActor(id);
        return convertToResponse(actor);
    }

    @Transactional
    public ActorResponse createActor(ActorRequest request) {
        Actor actor = new Actor();

        actor.setFullName(request.getFullName());
        actor.setPhone(request.getPhone());
        actor.setEmail(request.getEmail());
        actor.setNotes(request.getNotes());
        actor.setActive(request.isActive());
        actor.setCreatedAt(LocalDateTime.now());

        Actor savedActor = actorRepository.save(actor);

        return convertToResponse(savedActor);
    }

    @Transactional
    public ActorResponse updateActor(Long id, ActorRequest request) {
        Actor actor = findActor(id);

        actor.setFullName(request.getFullName());
        actor.setPhone(request.getPhone());
        actor.setEmail(request.getEmail());
        actor.setNotes(request.getNotes());
        actor.setActive(request.isActive());

        Actor updatedActor = actorRepository.save(actor);

        return convertToResponse(updatedActor);
    }

    @Transactional
    public void deleteActor(Long id) {
        Actor actor = findActor(id);
        actorRepository.delete(actor);
    }

    private Actor findActor(Long id) {
        return actorRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Актёр с ID " + id + " не найден"
                ));
    }

    private ActorResponse convertToResponse(Actor actor) {
        return new ActorResponse(
                actor.getId(),
                actor.getFullName(),
                actor.getPhone(),
                actor.getEmail(),
                actor.getNotes(),
                actor.isActive(),
                actor.getCreatedAt()
        );
    }
}
