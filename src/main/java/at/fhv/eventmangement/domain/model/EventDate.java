package at.fhv.eventmangement.domain.model;

import at.fhv.eventmangement.domain.IDs.EventDateId;
import java.time.LocalDateTime;

public class EventDate {
    private EventDateId id;
    private Event event;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private LocalDateTime created;
    private LocalDateTime updated;

    public static EventDate create(){
        return new EventDate();
    }

    public EventDate(){
    }

    public EventDate(EventDateId id, Event event, LocalDateTime startTime, LocalDateTime endTime, LocalDateTime created, LocalDateTime updated) {
        this.id = id;
        this.event = event;
        this.startTime = startTime;
        this.endTime = endTime;
        this.created = created;
        this.updated = updated;
    }

    public LocalDateTime getCreated() {
        return created;
    }

    public EventDate setCreated(LocalDateTime created) {
        this.created = created;
        return this;
    }

    public EventDateId getId() {
        return id;
    }

    public EventDate setId(EventDateId id) {
        this.id = id;
        return this;
    }

    public Event getEvent() {
        return event;
    }

    public EventDate setEvent(Event event) {
        this.event = event;
        return this;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public EventDate setStartTime(LocalDateTime startTime) {
        this.startTime = startTime;
        return this;
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }

    public EventDate setEndTime(LocalDateTime endTime) {
        this.endTime = endTime;
        return this;
    }

    public LocalDateTime getUpdated() {
        return updated;
    }

    public EventDate setUpdated(LocalDateTime updated) {
        this.updated = updated;
        return this;
    }
}