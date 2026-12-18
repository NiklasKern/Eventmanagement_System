package at.fhv.eventmangement.domain.model;

import at.fhv.eventmangement.domain.IDs.CustomerId;
import at.fhv.eventmangement.domain.IDs.EventParticipantId;
import at.fhv.eventmangement.domain.exceptions.DomainValidationException;
import at.fhv.eventmangement.domain.exceptions.ValidationError;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class EventParticipant {
    private EventParticipantId id;
    private EventBooking eventBooking;
    private CustomerId customerId;
    private String name;
    private boolean checkedIn;
    private boolean checkedOut;
    private LocalDateTime created;
    private LocalDateTime updated;

    public EventParticipant(Builder b) {
        this.id = b.id;
        this.eventBooking = b.eventBooking;
        this.customerId = b.customerId;
        this.name = b.name;
        this.checkedIn = b.checkedIn;
        this.checkedOut = b.checkedOut;
        this.created = b.created;
        this.updated = b.updated;
    }

    public static Builder builder(){
        return new Builder();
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

    public static final class Builder
    {
        private EventParticipantId id;
        private EventBooking eventBooking;
        private CustomerId customerId;
        private String name;
        private boolean checkedIn;
        private boolean checkedOut;
        private LocalDateTime created;
        private LocalDateTime updated;

        public Builder setId(EventParticipantId id) {
            this.id = id;
            return this;
        }

        public Builder setEventBooking(EventBooking eventBooking) {
            this.eventBooking = eventBooking;
            return this;
        }

        public Builder setCustomerId(CustomerId customerId) {
            this.customerId = customerId;
            return this;
        }

        public Builder setName(String name) {
            this.name = name;
            return this;
        }

        public Builder setCheckedIn(boolean checkedIn) {
            this.checkedIn = checkedIn;
            return this;
        }

        public Builder setCheckedOut(boolean checkedOut) {
            this.checkedOut = checkedOut;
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

        public EventParticipant build()
        {
            List<ValidationError> errors = new ArrayList<>();

            if(name == null || name.isBlank())
            {
                errors.add(new ValidationError("name","must not be empty"));
            }

            if (!errors.isEmpty()) {
                throw new DomainValidationException("EventParticipant", errors);
            }

            return new EventParticipant(this);
        }
    }
}
