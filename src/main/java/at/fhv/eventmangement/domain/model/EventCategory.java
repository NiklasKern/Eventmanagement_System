package at.fhv.eventmangement.domain.model;

import at.fhv.eventmangement.domain.IDs.EventCategoryId;

import java.time.LocalDateTime;

public class EventCategory {
    private EventCategoryId id;
    private String categoryName;
    private LocalDateTime created;
    private LocalDateTime updated;

    public static EventCategory create(){
        return new EventCategory();
    }

    //Creates a new event category with a trimmed name.

    public static EventCategory create(String categoryName) {
        return EventCategory.create()
                .setCategoryName(categoryName != null ? categoryName.trim() : null);
    }

    public EventCategory(){
    }

    public EventCategory(EventCategoryId id, String categoryName, LocalDateTime created, LocalDateTime updated) {
        this.id = id;
        this.categoryName = categoryName;
        this.created = created;
        this.updated = updated;
    }

    public EventCategoryId getId() {
        return id;
    }

    public EventCategory setId(EventCategoryId id) {
        this.id = id;
        return this;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public EventCategory setCategoryName(String categoryName) {
        this.categoryName = categoryName;
        return this;
    }

    public LocalDateTime getCreated() {
        return created;
    }

    public EventCategory setCreated(LocalDateTime created) {
        this.created = created;
        return this;
    }

    public LocalDateTime getUpdated() {
        return updated;
    }

    public EventCategory setUpdated(LocalDateTime updated) {
        this.updated = updated;
        return this;
    }
}