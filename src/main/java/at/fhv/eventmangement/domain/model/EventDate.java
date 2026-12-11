package at.fhv.eventmangement.domain.model;

import at.fhv.eventmangement.domain.IDs.EventDateId;
import at.fhv.eventmangement.domain.exceptions.EventDateHasBookingsException;
import at.fhv.eventmangement.domain.exceptions.MaxParticipantsBelowBookedPlacesException;
import java.time.LocalDateTime;
import org.jilt.Builder;

public class EventDate {
    private EventDateId id;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private LocalDateTime created;
    private LocalDateTime updated;

    @Builder
    public EventDate(EventDateId id, LocalDateTime startTime, LocalDateTime endTime, LocalDateTime created, LocalDateTime updated) {
        this.id = id;
        this.startTime = startTime;
        this.endTime = endTime;
        this.created = created;
        this.updated = updated;
    }

    public LocalDateTime getCreated() {
        return created;
    }

    public EventDateId getId() {
        return id;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }

    public LocalDateTime getUpdated() {
        return updated;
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