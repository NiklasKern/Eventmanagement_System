package at.fhv.eventmangement.domain.model;

import at.fhv.eventmangement.domain.IDs.EventCategoryId;
import at.fhv.eventmangement.domain.IDs.EventDateId;
import at.fhv.eventmangement.domain.IDs.EventId;
import at.fhv.eventmangement.domain.IDs.EventOrganizerId;
import at.fhv.eventmangement.domain.exceptions.DomainValidationException;
import at.fhv.eventmangement.domain.exceptions.EventAlreadyCancelledException;
import at.fhv.eventmangement.domain.exceptions.EventDateNotFoundException;
import at.fhv.eventmangement.domain.exceptions.EventNotBookableException;
import at.fhv.eventmangement.domain.exceptions.NotEnoughPlacesException;
import at.fhv.eventmangement.domain.exceptions.ValidationError;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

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

    public Event(Builder b) {
        this.updated = b.updated;
        this.created = b.created;
        this.eventDates = b.eventDates != null ? b.eventDates : new ArrayList<>();
        this.eventOrganizerId = b.eventOrganizerId;
        this.eventCategoryId = b.eventCategoryId;
        this.eventStatus = b.eventStatus;
        this.maxParticipants = b.maxParticipants;
        this.minParticipants = b.minParticipants;
        this.price = b.price;
        this.location = b.location;
        this.description = b.description;
        this.name = b.name;
        this.id = b.id;
    }

    public static Builder builder(){
        return new Builder();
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
        return EventDate.builder()
                .setStartTime(startTime)
                .setEndTime(endTime)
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
        return findDate(eventDateId).orElseGet(() -> new EventDate(EventDate.builder()));
    }

    private Optional<EventDate> findDate(EventDateId eventDateId) {
        return this.eventDates.stream()
                .filter(d -> d.getId() != null && d.getId().equals(eventDateId))
                .findFirst();
    }

    public static final class Builder
    {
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
        private List<EventDate> eventDates;
        private LocalDateTime created;
        private LocalDateTime updated;

        public Builder setId(EventId id) {
            this.id = id;
            return this;
        }

        public Builder setName(String name) {
            this.name = name;
            return this;
        }

        public Builder setDescription(String description) {
            this.description = description;
            return this;
        }

        public Builder setLocation(String location) {
            this.location = location;
            return this;
        }

        public Builder setPrice(BigDecimal price) {
            this.price = price;
            return this;
        }

        public Builder setMinParticipants(int minParticipants) {
            this.minParticipants = minParticipants;
            return this;
        }

        public Builder setMaxParticipants(int maxParticipants) {
            this.maxParticipants = maxParticipants;
            return this;
        }

        public Builder setEventStatus(EventStatus eventStatus) {
            this.eventStatus = eventStatus;
            return this;
        }

        public Builder setEventCategoryId(EventCategoryId eventCategoryId) {
            this.eventCategoryId = eventCategoryId;
            return this;
        }

        public Builder setEventOrganizerId(EventOrganizerId eventOrganizerId) {
            this.eventOrganizerId = eventOrganizerId;
            return this;
        }

        public Builder setEventDates(List<EventDate> eventDates) {
            this.eventDates = eventDates;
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

        public Event build()
        {
            List<ValidationError> errors = new ArrayList<>();

            if(name == null || name.isBlank())
            {
                errors.add(new ValidationError("name","must not be empty"));
            }

            if(location == null || location.isBlank())
            {
                errors.add(new ValidationError("location","must not be empty"));
            }

            if(price == null || price.signum() <= 0)
            {
                errors.add(new ValidationError("price","must be greater than 0"));
            }

            if(minParticipants <= 0)
            {
                errors.add(new ValidationError("minParticipants","must be greater than 0"));
            }

            if(maxParticipants <= 0)
            {
                errors.add(new ValidationError("maxParticipants","must be greater than 0"));
            }

            if(maxParticipants < minParticipants)
            {
                errors.add(new ValidationError("maxParticipants","must not be less than minimum participants"));
            }

            if(eventStatus == null)
            {
                errors.add(new ValidationError("eventStatus","must not be null"));
            }

            if(eventCategoryId == null)
            {
                errors.add(new ValidationError("eventCategoryId","must not be null"));
            }

            if (!errors.isEmpty()) {
                throw new DomainValidationException("Event", errors);
            }

            return new Event(this);
        }
    }
}
