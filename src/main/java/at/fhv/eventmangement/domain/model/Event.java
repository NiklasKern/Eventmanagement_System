package at.fhv.eventmangement.domain.model;

import at.fhv.eventmangement.domain.exceptions.EventAlreadyCancelledException;
import at.fhv.eventmangement.domain.exceptions.EventNotBookableException;
import at.fhv.eventmangement.domain.exceptions.NotEnoughPlacesException;
import java.time.LocalDateTime;
import lombok.*;
import lombok.experimental.SuperBuilder;
import java.util.UUID;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@SuperBuilder
@AllArgsConstructor
public class Event extends BaseModel{
    private String name;
    private String description;
    private String location;
    private BigDecimal price;
    private int minParticipants;
    private int maxParticipants;
    private EventStatus eventStatus;
    private EventCategory eventCategory;
    private EventOrganizer eventOrganizer;
    @Builder.Default
    private List<EventDate> eventDates = new ArrayList<>();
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
            EventCategory category,
            EventOrganizer organizer) {
        return Event.builder()
                .name(name)
                .description(description != null ? description : "")
                .location(location)
                .price(price)
                .minParticipants(minParticipants)
                .maxParticipants(maxParticipants)
                .eventStatus(EventStatus.ACTIVE)
                .eventCategory(category)
                .eventOrganizer(organizer)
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

    //Creates a new event date linked to this event.

    public EventDate createDate(LocalDateTime startTime, LocalDateTime endTime) {
        return EventDate.builder()
                .event(this)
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
            EventCategory category,
            List<EventDate> updatedDates) {
        this.name = name != null ? name.trim() : null;
        this.description = description != null ? description : "";
        this.location = location;
        this.price = price;
        this.minParticipants = minParticipants;
        this.maxParticipants = maxParticipants;
        this.eventCategory = category;
        this.eventDates.clear();
        this.eventDates.addAll(updatedDates);
    }
    // Finds the event date matching the given ID, or returns an unsaved placeholder date linked to this event.

    public EventDate resolveDateOrPlaceholder(UUID eventDateId) {
        EventDate date = this.eventDates.stream()
                .filter(d -> d.getId() != null && d.getId().equals(eventDateId))
                .findFirst()
                .orElseGet(() -> EventDate.builder().build());
        date.setEvent(this);
        return date;
    }
}