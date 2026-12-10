package at.fhv.eventmangement.domain.model;

import at.fhv.eventmangement.domain.IDs.CustomerId;
import at.fhv.eventmangement.domain.IDs.EventParticipantId;

import java.time.LocalDateTime;

public class EventParticipant {
    private EventParticipantId id;
    private EventBooking eventBooking;
    private CustomerId customerId;
    private String name;
    private boolean checkedIn;
    private boolean checkedOut;
    private LocalDateTime created;
    private LocalDateTime updated;

    public static EventParticipant create(){
        return new EventParticipant();
    }

    public EventParticipant(){
    }

    public EventParticipant(EventParticipantId id, EventBooking eventBooking, CustomerId customerId, String name, boolean checkedIn, boolean checkedOut, LocalDateTime created, LocalDateTime updated) {
        this.id = id;
        this.eventBooking = eventBooking;
        this.customerId = customerId;
        this.name = name;
        this.checkedIn = checkedIn;
        this.checkedOut = checkedOut;
        this.created = created;
        this.updated = updated;
    }

    public EventParticipantId getId() {
        return id;
    }

    public EventParticipant setId(EventParticipantId id) {
        this.id = id;
        return this;
    }

    public EventBooking getEventBooking() {
        return eventBooking;
    }

    public EventParticipant setEventBooking(EventBooking eventBooking) {
        this.eventBooking = eventBooking;
        return this;
    }

    public CustomerId getCustomerId() {
        return customerId;
    }

    public EventParticipant setCustomerId(CustomerId customerId) {
        this.customerId = customerId;
        return this;
    }

    public String getName() {
        return name;
    }

    public EventParticipant setName(String name) {
        this.name = name;
        return this;
    }

    public boolean isCheckedIn() {
        return checkedIn;
    }

    public EventParticipant setCheckedIn(boolean checkedIn) {
        this.checkedIn = checkedIn;
        return this;
    }

    public boolean isCheckedOut() {
        return checkedOut;
    }

    public EventParticipant setCheckedOut(boolean checkedOut) {
        this.checkedOut = checkedOut;
        return this;
    }

    public LocalDateTime getCreated() {
        return created;
    }

    public EventParticipant setCreated(LocalDateTime created) {
        this.created = created;
        return this;
    }

    public LocalDateTime getUpdated() {
        return updated;
    }

    public EventParticipant setUpdated(LocalDateTime updated) {
        this.updated = updated;
        return this;
    }
}