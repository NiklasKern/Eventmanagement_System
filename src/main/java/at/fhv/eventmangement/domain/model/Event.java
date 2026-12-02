package at.fhv.eventmangement.domain.model;

import at.fhv.eventmangement.domain.IDs.EventId;
import at.fhv.eventmangement.domain.exceptions.EventAlreadyCancelledException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Event {
    private EventId id;
    private String name;
    private String description;
    private String location;
    private BigDecimal price;
    private int minParticipants;
    private int maxParticipants;
    private EventStatus eventStatus;
    private EventCategory eventCategory;
    private EventOrganizer eventOrganizer;
    private List<EventDate> eventDates = new ArrayList<>();
    private LocalDateTime created;
    private LocalDateTime updated;

    public static Event create() {
            return new Event();
    }

    public Event() {
    }

    public Event(LocalDateTime updated, LocalDateTime created, List<EventDate> eventDates, EventOrganizer eventOrganizer, EventCategory eventCategory, EventStatus eventStatus, int maxParticipants, int minParticipants, BigDecimal price, String location, String description, String name, EventId id) {
        this.updated = updated;
        this.created = created;
        this.eventDates = eventDates;
        this.eventOrganizer = eventOrganizer;
        this.eventCategory = eventCategory;
        this.eventStatus = eventStatus;
        this.maxParticipants = maxParticipants;
        this.minParticipants = minParticipants;
        this.price = price;
        this.location = location;
        this.description = description;
        this.name = name;
        this.id = id;
    }

    public EventId getId() {
        return id;
    }

    public Event setId(EventId id) {
        this.id = id;
        return this;
    }

    public String getName() {
        return name;
    }

    public Event setName(String name) {
        this.name = name;
        return this;
    }

    public String getDescription() {
        return description;
    }

    public Event setDescription(String description) {
        this.description = description;
        return this;
    }

    public String getLocation() {
        return location;
    }

    public Event setLocation(String location) {
        this.location = location;
        return this;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public Event setPrice(BigDecimal price) {
        this.price = price;
        return this;
    }

    public int getMinParticipants() {
        return minParticipants;
    }

    public Event setMinParticipants(int minParticipants) {
        this.minParticipants = minParticipants;
        return this;
    }

    public int getMaxParticipants() {
        return maxParticipants;
    }

    public Event setMaxParticipants(int maxParticipants) {
        this.maxParticipants = maxParticipants;
        return this;
    }

    public EventStatus getEventStatus() {
        return eventStatus;
    }

    public Event setEventStatus(EventStatus eventStatus) {
        this.eventStatus = eventStatus;
        return this;
    }

    public EventCategory getEventCategory() {
        return eventCategory;
    }

    public Event setEventCategory(EventCategory eventCategory) {
        this.eventCategory = eventCategory;
        return this;
    }

    public EventOrganizer getEventOrganizer() {
        return eventOrganizer;
    }

    public Event setEventOrganizer(EventOrganizer eventOrganizer) {
        this.eventOrganizer = eventOrganizer;
        return this;
    }

    public List<EventDate> getEventDates() {
        return eventDates;
    }

    public Event setEventDates(List<EventDate> eventDates) {
        this.eventDates = eventDates;
        return this;
    }

    public LocalDateTime getCreated() {
        return created;
    }

    public Event setCreated(LocalDateTime created) {
        this.created = created;
        return this;
    }

    public LocalDateTime getUpdated() {
        return updated;
    }

    public Event setUpdated(LocalDateTime updated) {
        this.updated = updated;
        return this;
    }

    public void cancel() throws EventAlreadyCancelledException {
        if (this.eventStatus == EventStatus.CANCELLED) {
            throw new EventAlreadyCancelledException();
        }
        this.eventStatus = EventStatus.CANCELLED;
    }

    public boolean isCancelled() {
        return this.eventStatus == EventStatus.CANCELLED;
    }
}