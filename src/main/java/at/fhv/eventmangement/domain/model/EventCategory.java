package at.fhv.eventmangement.domain.model;

import at.fhv.eventmangement.domain.IDs.EventCategoryId;

import java.time.LocalDateTime;
import org.jilt.Builder;

public class EventCategory {
    private EventCategoryId id;
    private String categoryName;
    private LocalDateTime created;
    private LocalDateTime updated;

    //Creates a new event category with a trimmed name.

    public static EventCategory create(String categoryName) {
        return EventCategoryBuilder.eventCategory()
                .categoryName(categoryName != null ? categoryName.trim() : null)
                .build();
    }

    @Builder
    public EventCategory(EventCategoryId id, String categoryName, LocalDateTime created, LocalDateTime updated) {
        this.id = id;
        this.categoryName = categoryName;
        this.created = created;
        this.updated = updated;
    }

    public EventCategoryId getId() {
        return id;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public LocalDateTime getCreated() {
        return created;
    }

    public LocalDateTime getUpdated() {
        return updated;
    }
}