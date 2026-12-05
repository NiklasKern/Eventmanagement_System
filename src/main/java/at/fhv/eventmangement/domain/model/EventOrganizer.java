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

    // Creates a new event organizer with trimmed contact information.

    public static EventOrganizer create(String name, String address, String email) {
        return EventOrganizer.create()
                .setContactInfo(ContactInfo.create()
                        .setName(name != null ? name.trim() : null)
                        .setAddress(address != null ? address.trim() : null)
                        .setEmail(email != null ? email.trim() : null));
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