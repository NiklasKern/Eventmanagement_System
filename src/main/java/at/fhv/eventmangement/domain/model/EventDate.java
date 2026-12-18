package at.fhv.eventmangement.domain.model;

import at.fhv.eventmangement.domain.IDs.EventDateId;
import at.fhv.eventmangement.domain.exceptions.DomainValidationException;
import at.fhv.eventmangement.domain.exceptions.EventDateHasBookingsException;
import at.fhv.eventmangement.domain.exceptions.MaxParticipantsBelowBookedPlacesException;
import at.fhv.eventmangement.domain.exceptions.ValidationError;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class EventDate {
    private EventDateId id;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private LocalDateTime created;
    private LocalDateTime updated;

    public EventDate(Builder b) {
        this.id = b.id;
        this.startTime = b.startTime;
        this.endTime = b.endTime;
        this.created = b.created;
        this.updated = b.updated;
    }

    public static Builder builder(){
        return new Builder();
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

    public static final class Builder
    {
        private EventDateId id;
        private LocalDateTime startTime;
        private LocalDateTime endTime;
        private LocalDateTime created;
        private LocalDateTime updated;

        public Builder setId(EventDateId id) {
            this.id = id;
            return this;
        }

        public Builder setStartTime(LocalDateTime startTime) {
            this.startTime = startTime;
            return this;
        }

        public Builder setEndTime(LocalDateTime endTime) {
            this.endTime = endTime;
            return this;
        }

        public Builder setCreated(LocalDateTime created) {
            this.created = created;
            return this;
        }

        public Builder setUpdated(LocalDateTime updated) {
            this.updated = updated;
            return this;
        }

        public EventDate build()
        {
            List<ValidationError> errors = new ArrayList<>();

            if(startTime == null)
            {
                errors.add(new ValidationError("startTime","must not be null"));
            }

            if(endTime == null)
            {
                errors.add(new ValidationError("endTime","must not be null"));
            }

            if(startTime != null && endTime != null && !endTime.isAfter(startTime))
            {
                errors.add(new ValidationError("endTime","event end has to be after event start"));
            }

            if (!errors.isEmpty()) {
                throw new DomainValidationException("EventDate", errors);
            }

            return new EventDate(this);
        }
    }
}
