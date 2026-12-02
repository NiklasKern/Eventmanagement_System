package at.fhv.eventmangement.domain.repositories;

import at.fhv.eventmangement.domain.IDs.EventOrganizerId;

import at.fhv.eventmangement.domain.IDs.EventId;

import at.fhv.eventmangement.domain.model.Event;
import at.fhv.eventmangement.domain.model.EventStatus;

import java.util.List;
import java.util.Optional;

public interface EventRepository {
    List<Event> findAll();
    List<Event> findByEventStatus(EventStatus eventStatus);
    Event save(Event event);
    boolean existsByName(String name);
    Optional<Event> findById(EventId id);
    List<Event> search(EventSearchCriteria searchCriteria);
    List<String> findLocations(EventStatus eventStatus);
    List<Event> findByEventOrganizerId(EventOrganizerId organizerId);
}
