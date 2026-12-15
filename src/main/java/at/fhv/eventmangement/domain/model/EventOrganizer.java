package at.fhv.eventmangement.domain.model;

import at.fhv.eventmangement.domain.IDs.EventOrganizerId;

import java.time.LocalDateTime;
import org.jilt.Builder;

public class EventOrganizer {
    private EventOrganizerId id;
    private ContactInfo contactInfo;
    private LocalDateTime created;
    private LocalDateTime updated;

    @Builder
    public EventOrganizer(EventOrganizerId id, ContactInfo contactInfo, LocalDateTime created, LocalDateTime updated) {
        this.id = id;
        this.contactInfo = contactInfo;
        this.created = created;
        this.updated = updated;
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
}