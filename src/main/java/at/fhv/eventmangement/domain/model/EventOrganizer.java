package at.fhv.eventmangement.domain.model;

import at.fhv.eventmangement.domain.IDs.EventOrganizerId;

import java.time.LocalDateTime;

public class EventOrganizer {
    private EventOrganizerId id;
    private ContactInfo contactInfo;
    private LocalDateTime created;
    private LocalDateTime updated;

    public static EventOrganizer create(){
        return new EventOrganizer();
    }

    public EventOrganizer(){
    }

    public EventOrganizer(EventOrganizerId id, ContactInfo contactInfo, LocalDateTime created, LocalDateTime updated) {
        this.id = id;
        this.contactInfo = contactInfo;
        this.created = created;
        this.updated = updated;
    }

    public LocalDateTime getCreated() {
        return created;
    }

    public EventOrganizer setCreated(LocalDateTime created) {
        this.created = created;
        return this;
    }

    public EventOrganizerId getId() {
        return id;
    }

    public EventOrganizer setId(EventOrganizerId id) {
        this.id = id;
        return this;
    }

    public ContactInfo getContactInfo() {
        return contactInfo;
    }

    public EventOrganizer setContactInfo(ContactInfo contactInfo) {
        this.contactInfo = contactInfo;
        return this;
    }

    public LocalDateTime getUpdated() {
        return updated;
    }

    public EventOrganizer setUpdated(LocalDateTime updated) {
        this.updated = updated;
        return this;
    }
}