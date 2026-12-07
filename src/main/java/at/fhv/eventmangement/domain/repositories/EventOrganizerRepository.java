package at.fhv.eventmangement.domain.repositories;

import at.fhv.eventmangement.domain.IDs.EventOrganizerId;

import at.fhv.eventmangement.domain.model.EventOrganizer;

import java.util.List;
import java.util.Optional;

public interface EventOrganizerRepository {
    EventOrganizer save(EventOrganizer eventOrganizer);
    Optional<EventOrganizer> findByContactInfoName(String name);
    Optional<EventOrganizer> findById(EventOrganizerId id);
    boolean existsByContactInfoNameIgnoreCase(String name);
    List<EventOrganizer> findAll();
}
