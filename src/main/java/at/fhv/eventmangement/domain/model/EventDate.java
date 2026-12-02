package at.fhv.eventmangement.domain.model;

import at.fhv.eventmangement.domain.exceptions.EventDateHasBookingsException;
import at.fhv.eventmangement.domain.exceptions.MaxParticipantsBelowBookedPlacesException;
import java.util.UUID;
import lombok.*;
import lombok.experimental.SuperBuilder;


import java.time.LocalDateTime;

@Getter
@Setter
@SuperBuilder
@AllArgsConstructor
public class EventDate extends BaseModel {
    private Event event;
    private LocalDateTime startTime;
    private LocalDateTime endTime;

    /**
     * Checks whether this event date belongs to the given event ID
     */
    public boolean belongsTo(UUID eventId) {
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