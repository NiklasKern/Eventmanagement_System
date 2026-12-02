package at.fhv.eventmangement.domain.repositories;

import at.fhv.eventmangement.domain.IDs.EventCategoryId;

import at.fhv.eventmangement.domain.model.EventCategory;

import java.util.List;
import java.util.Optional;

public interface EventCategoryRepository {
    List<EventCategory> findAll();
    Optional<EventCategory> findById(EventCategoryId id);
    EventCategory save(EventCategory eventCategory);
    boolean existsByCategoryNameIgnoreCase(String categoryName);
}
