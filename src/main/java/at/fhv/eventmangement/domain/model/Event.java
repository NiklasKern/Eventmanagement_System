package at.fhv.eventmangement.domain.model;

import at.fhv.eventmangement.domain.IDs.EventCategoryId;
import at.fhv.eventmangement.domain.IDs.EventId;
import at.fhv.eventmangement.domain.IDs.EventDateId;
import at.fhv.eventmangement.domain.IDs.EventOrganizerId;
import at.fhv.eventmangement.domain.exceptions.EventAlreadyCancelledException;
import at.fhv.eventmangement.domain.exceptions.EventDateNotFoundException;
import at.fhv.eventmangement.domain.exceptions.EventNotBookableException;
import at.fhv.eventmangement.domain.exceptions.NotEnoughPlacesException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.jilt.Builder;

public class Event {
    private EventId id;
    private String name;
    private String description;
    private String location;
    private BigDecimal price;
    private int minParticipants;
    private int maxParticipants;
    private EventStatus eventStatus;
    private EventCategoryId eventCategoryId;
    private EventOrganizerId eventOrganizerId;
    private List<EventDate> eventDates = new ArrayList<>();
    private LocalDateTime created;
    private LocalDateTime updated;

    @Builder
    public Event(LocalDateTime updated, LocalDateTime created, List<EventDate> eventDates, EventOrganizerId eventOrganizerId, EventCategoryId eventCategoryId, EventStatus eventStatus, int maxParticipants, int minParticipants, BigDecimal price, String location, String description, String name, EventId id) {
        this.updated = updated;
        this.created = created;
        this.eventDates = eventDates != null ? eventDates : new ArrayList<>();
        this.eventOrganizerId = eventOrganizerId;
        this.eventCategoryId = eventCategoryId;
        this.eventStatus = eventStatus;
        this.maxParticipants = maxParticipants;
        this.minParticipants = minParticipants;
        this.price = price;
        this.location = location;
        this.description = description;
        this.name = name;
        this.id = id;
    }

    public EventId getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public String getLocation() {
        return location;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public int getMinParticipants() {
        return minParticipants;
    }

    public int getMaxParticipants() {
        return maxParticipants;
    }

    public EventStatus getEventStatus() {
        return eventStatus;
    }

    public EventCategoryId getEventCategoryId() {
        return eventCategoryId;
    }

    public EventOrganizerId getEventOrganizerId() {
        return eventOrganizerId;
    }

    public List<EventDate> getEventDates() {
        return eventDates;
    }

    public LocalDateTime getCreated() {
        return created;
    }

    public LocalDateTime getUpdated() {
        return updated;
    }

    public void cancel() throws EventAlreadyCancelledException {
        if (this.eventStatus == EventStatus.CANCELLED) {
            throw new EventAlreadyCancelledException();
        }
        this.eventStatus = EventStatus.CANCELLED;
    }

    /**
     * Creates a new active event with its initial details.
     */
    public static Event create(
            String name,
            String description,
            String location,
            BigDecimal price,
            int minParticipants,
            int maxParticipants,
            EventCategoryId categoryId,
            EventOrganizerId organizerId) {
        return EventBuilder.event()
                .name(name)
                .description(description != null ? description : "")
                .location(location)
                .price(price)
                .minParticipants(minParticipants)
                .maxParticipants(maxParticipants)
                .eventStatus(EventStatus.ACTIVE)
                .eventCategoryId(categoryId)
                .eventOrganizerId(organizerId)
                .build();
    }

    /**
     * Creates and adds a new scheduled date to this event.
     */
    public EventDate addDate(LocalDateTime startTime, LocalDateTime endTime) {
        EventDate eventDate = createDate(startTime, endTime);
        this.eventDates.add(eventDate);
        return eventDate;
    }

    public boolean isCancelled() {
        return this.eventStatus == EventStatus.CANCELLED;
    }

    //Ensures the event is active and open for bookings//

    public void ensureBookable() throws EventNotBookableException {
        if (this.eventStatus != EventStatus.ACTIVE) {
            throw new EventNotBookableException();
        }
    }
    //Ensures enough capacity remains for the requested number of places//

    public void ensureEnoughPlaces(int alreadyBooked, int requestedPlaces) throws NotEnoughPlacesException {
        int remainingPlaces = this.maxParticipants - alreadyBooked;
        if (requestedPlaces > remainingPlaces) {
            throw new NotEnoughPlacesException(remainingPlaces);
        }
    }
    //Calculates the total price for the given number of places//
    public BigDecimal calculatePrice(int places) {
        return this.price.multiply(BigDecimal.valueOf(places));
    }

    //Checks whether this event already has the given name (case-insensitive).
     //
    public boolean hasName(String otherName) {
        return this.name != null && this.name.equalsIgnoreCase(otherName);
    }

    //Creates a new event date for this event.

    public EventDate createDate(LocalDateTime startTime, LocalDateTime endTime) {
        return EventDateBuilder.eventDate()
                .startTime(startTime)
                .endTime(endTime)
                .build();
    }

    //Updates the event's details and replaces its scheduled dates.

    public void updateDetails(
            String name,
            String description,
            String location,
            BigDecimal price,
            int minParticipants,
            int maxParticipants,
            EventCategoryId categoryId,
            List<EventDate> updatedDates) {
        this.name = name != null ? name.trim() : null;
        this.description = description != null ? description : "";
        this.location = location;
        this.price = price;
        this.minParticipants = minParticipants;
        this.maxParticipants = maxParticipants;
        this.eventCategoryId = categoryId;
        this.eventDates.clear();
        this.eventDates.addAll(updatedDates);
    }

    public EventDate resolveDateOrThrow(EventDateId eventDateId) throws EventDateNotFoundException {
        return findDate(eventDateId).orElseThrow(EventDateNotFoundException::new);
    }

    // Finds the event date matching the given ID, or returns an unsaved placeholder date.

    public EventDate resolveDateOrPlaceholder(EventDateId eventDateId) {
        return findDate(eventDateId).orElseGet(() -> EventDateBuilder.eventDate().build());
    }

    private Optional<EventDate> findDate(EventDateId eventDateId) {
        return this.eventDates.stream()
                .filter(d -> d.getId() != null && d.getId().equals(eventDateId))
                .findFirst();
    }
}