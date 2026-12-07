package at.fhv.eventmangement.domain.repositories;

import at.fhv.eventmangement.domain.IDs.EventDateId;

import at.fhv.eventmangement.domain.model.EventDate;

import java.util.Optional;

public interface EventDateRepository {
    EventDate save(EventDate eventDate);
    Optional<EventDate> findById(EventDateId id);
}
