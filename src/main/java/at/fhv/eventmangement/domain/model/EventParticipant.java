package at.fhv.eventmangement.domain.model;

import at.fhv.eventmangement.domain.IDs.CustomerId;
import at.fhv.eventmangement.domain.IDs.EventParticipantId;

import java.time.LocalDateTime;
import org.jilt.Builder;

public class EventParticipant {
    private EventParticipantId id;
    private EventBooking eventBooking;
    private CustomerId customerId;
    private String name;
    private boolean checkedIn;
    private boolean checkedOut;
    private LocalDateTime created;
    private LocalDateTime updated;

    @Builder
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

    public EventBooking getEventBooking() {
        return eventBooking;
    }

    public CustomerId getCustomerId() {
        return customerId;
    }

    public String getName() {
        return name;
    }

    public boolean isCheckedIn() {
        return checkedIn;
    }

    public boolean isCheckedOut() {
        return checkedOut;
    }

    public LocalDateTime getCreated() {
        return created;
    }

    public LocalDateTime getUpdated() {
        return updated;
    }
}