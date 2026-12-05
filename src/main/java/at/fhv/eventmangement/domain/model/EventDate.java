package at.fhv.eventmangement.domain.model;

import at.fhv.eventmangement.domain.IDs.EventDateId;
import at.fhv.eventmangement.domain.IDs.EventId;
import at.fhv.eventmangement.domain.exceptions.EventDateHasBookingsException;
import at.fhv.eventmangement.domain.exceptions.MaxParticipantsBelowBookedPlacesException;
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

    /**
     * Checks whether this event date belongs to the given event ID
     */
    public boolean belongsTo(EventId eventId) {
        return this.event != null && eventId != null && eventId.equals(this.event.getId());
    }
    /**
     * Checks whether this event date starts after the given reference time
     */
    public boolean startsAfter(LocalDateTime referenceTime) {
        return this.startTime != null && this.startTime.isAfter(referenceTime);
    }


    /**
     * Ensures the new maximum participant limit still fits the already booked places for this date.
     */
    public void ensureFitsMaxParticipants(int newMaxParticipants, int bookedPlaces)
            throws MaxParticipantsBelowBookedPlacesException {
        if (newMaxParticipants < bookedPlaces) {
            throw new MaxParticipantsBelowBookedPlacesException(bookedPlaces);
        }
    }

    /**
     * Ensures this date has no active bookings before it can be removed.
     */
    public void ensureRemovable(boolean hasActiveBookings) throws EventDateHasBookingsException {
        if (hasActiveBookings) {
            throw new EventDateHasBookingsException();
        }
    }

    /**
     * Updates the start and end time of this event date.
     */
    public void reschedule(LocalDateTime startTime, LocalDateTime endTime) {
        this.startTime = startTime;
        this.endTime = endTime;
    }
}