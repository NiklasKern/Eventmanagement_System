package at.fhv.eventmangement.domain.model;

import at.fhv.eventmangement.domain.IDs.EventOrganizerId;
import at.fhv.eventmangement.domain.exceptions.DomainValidationException;
import at.fhv.eventmangement.domain.exceptions.ValidationError;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class EventOrganizer {
    private EventOrganizerId id;
    private ContactInfo contactInfo;
    private LocalDateTime created;
    private LocalDateTime updated;

    public EventOrganizer(Builder b) {
        this.id = b.id;
        this.contactInfo = b.contactInfo;
        this.created = b.created;
        this.updated = b.updated;
    }

    public static Builder builder(){
        return new Builder();
    }

    public LocalDateTime getCreated() {
        return created;
    }

    public EventOrganizerId getId() {
        return id;
    }

    public ContactInfo getContactInfo() {
        return contactInfo;
    }

    public LocalDateTime getUpdated() {
        return updated;
    }

    public static final class Builder
    {
        private EventOrganizerId id;
        private ContactInfo contactInfo;
        private LocalDateTime created;
        private LocalDateTime updated;

        public Builder setId(EventOrganizerId id) {
            this.id = id;
            return this;
        }

        public Builder setContactInfo(ContactInfo contactInfo) {
            this.contactInfo = contactInfo;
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

        public EventOrganizer build()
        {
            List<ValidationError> errors = new ArrayList<>();

            if(contactInfo == null)
            {
                errors.add(new ValidationError("contactInfo","must not be null"));
            }

            if (!errors.isEmpty()) {
                throw new DomainValidationException("EventOrganizer", errors);
            }

            return new EventOrganizer(this);
        }
    }
}
