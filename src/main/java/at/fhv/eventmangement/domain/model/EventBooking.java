package at.fhv.eventmangement.domain.model;

import at.fhv.eventmangement.domain.IDs.CustomerId;
import at.fhv.eventmangement.domain.IDs.EventBookingId;
import at.fhv.eventmangement.domain.IDs.EventDateId;
import at.fhv.eventmangement.domain.IDs.EventId;
import at.fhv.eventmangement.domain.exceptions.DomainValidationException;
import at.fhv.eventmangement.domain.exceptions.EventDateNotFoundException;
import at.fhv.eventmangement.domain.exceptions.EventNotBookableException;
import at.fhv.eventmangement.domain.exceptions.NotEnoughPlacesException;
import at.fhv.eventmangement.domain.exceptions.ValidationError;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class EventBooking {
    private EventBookingId id;
    private String bookingNumber;
    private CustomerId customerId;
    private EventId eventId;
    private EventDateId eventDateId;
    private EventBookingType eventBookingType;
    private Integer places;
    private BigDecimal price;
    private PaymentMethod paymentMethod;
    private LocalDate optionDate;
    private LocalDate cancellationDate;
    private EventBookingStatus eventBookingStatus;
    private List<EventParticipant> eventParticipants = new ArrayList<>();
    private LocalDateTime created;
    private LocalDateTime updated;

    public EventBooking(Builder b) {
        this.updated = b.updated;
        this.created = b.created;
        this.eventParticipants = b.eventParticipants != null ? b.eventParticipants : new ArrayList<>();
        this.eventBookingStatus = b.eventBookingStatus;
        this.cancellationDate = b.cancellationDate;
        this.optionDate = b.optionDate;
        this.paymentMethod = b.paymentMethod;
        this.price = b.price;
        this.places = b.places;
        this.eventBookingType = b.eventBookingType;
        this.eventId = b.eventId;
        this.eventDateId = b.eventDateId;
        this.customerId = b.customerId;
        this.bookingNumber = b.bookingNumber;
        this.id = b.id;
    }

    public static Builder builder(){
        return new Builder();
    }

    public EventBookingId getId() {
        return id;
    }

    public LocalDate getCancellationDate() {
        return cancellationDate;
    }

    public String getBookingNumber() {
        return bookingNumber;
    }

    public CustomerId getCustomerId() {
        return customerId;
    }

    public EventId getEventId() {
        return eventId;
    }

    public EventDateId getEventDateId() {
        return eventDateId;
    }

    public EventBookingType getEventBookingType() {
        return eventBookingType;
    }

    public Integer getPlaces() {
        return places;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public PaymentMethod getPaymentMethod() {
        return paymentMethod;
    }

    public LocalDate getOptionDate() {
        return optionDate;
    }

    public EventBookingStatus getEventBookingStatus() {
        return eventBookingStatus;
    }

    public List<EventParticipant> getEventParticipants() {
        return eventParticipants;
    }

    public LocalDateTime getCreated() {
        return created;
    }

    public LocalDateTime getUpdated() {
        return updated;
    }

    public void cancel() {
        this.eventBookingStatus = EventBookingStatus.CANCELLED;
        this.cancellationDate = LocalDate.now();
    }

    /**
     * Creates a new confirmed booking after validating event bookability, capacity and calculating the total price.
     */
    public static EventBooking create(
            String bookingNumber,
            Event event,
            EventDateId eventDateId,
            CustomerId customerId,
            EventBookingType bookingType,
            Integer requestedPlaces,
            int alreadyBookedPlaces,
            PaymentMethod paymentMethod)
            throws EventDateNotFoundException, EventNotBookableException, NotEnoughPlacesException {

        EventDate eventDate = event.resolveDateOrThrow(eventDateId);
        event.ensureBookable();

        // Only group bookings choose the number of places
        int effectivePlaces = resolvePlaces(bookingType, requestedPlaces);
        event.ensureEnoughPlaces(alreadyBookedPlaces, effectivePlaces);

        return EventBooking.builder()
                .setBookingNumber(bookingNumber)
                .setEventId(event.getId())
                .setEventDateId(eventDate.getId())
                .setCustomerId(customerId)
                .setEventBookingType(bookingType)
                .setPlaces(effectivePlaces)
                .setPrice(event.calculatePrice(effectivePlaces))
                .setPaymentMethod(paymentMethod)
                .setEventBookingStatus(EventBookingStatus.CONFIRMED)
                .build();


    }

    /**
     * Resolves the effective number of places based on the booking type (only group bookings use the requested count).
     */
    public static int resolvePlaces(EventBookingType bookingType, Integer requestedPlaces) {
        return bookingType == EventBookingType.GROUP ? requestedPlaces : 1;
    }

    /**
     * Checks whether this booking belongs to the given customer ID.
     */
    public boolean belongsTo(CustomerId customerId) {
        return customerId != null && customerId.equals(this.customerId);
    }

    /**
     * Checks whether this booking is still active (neither cancelled nor expired).
     */
    public boolean isActive() {
        return this.eventBookingStatus != EventBookingStatus.CANCELLED
                && this.eventBookingStatus != EventBookingStatus.EXPIRED;
    }

    /**
     * Checks whether this booking is active and scheduled to start after the given reference time.
     */
    public boolean isUpcoming(EventDate eventDate, LocalDateTime referenceTime) {
        return isActive() && eventDate != null && eventDate.startsAfter(referenceTime);
    }

    /**
     * Creates a non-persisted preview booking used to calculate an interim invoice before checkout.
     */
    public static EventBooking createPreview(
            Event event,
            EventDateId eventDateId,
            CustomerId customerId,
            EventBookingType bookingType,
            Integer requestedPlaces,
            PaymentMethod paymentMethod) {

        int places = bookingType == EventBookingType.GROUP
                && requestedPlaces != null && requestedPlaces > 0 ? requestedPlaces : 1;

        return EventBooking.builder()
                .setCustomerId(customerId)
                .setEventId(event.getId())
                .setEventDateId(eventDateId)
                .setEventBookingType(bookingType)
                .setPlaces(places)
                .setPaymentMethod(paymentMethod)
                .build();
    }

    public static final class Builder
    {
        private EventBookingId id;
        private String bookingNumber;
        private CustomerId customerId;
        private EventId eventId;
        private EventDateId eventDateId;
        private EventBookingType eventBookingType;
        private Integer places;
        private BigDecimal price;
        private PaymentMethod paymentMethod;
        private LocalDate optionDate;
        private LocalDate cancellationDate;
        private EventBookingStatus eventBookingStatus;
        private List<EventParticipant> eventParticipants;
        private LocalDateTime created;
        private LocalDateTime updated;

        public Builder setId(EventBookingId id) {
            this.id = id;
            return this;
        }

        public Builder setBookingNumber(String bookingNumber) {
            this.bookingNumber = bookingNumber;
            return this;
        }

        public Builder setCustomerId(CustomerId customerId) {
            this.customerId = customerId;
            return this;
        }

        public Builder setEventId(EventId eventId) {
            this.eventId = eventId;
            return this;
        }

        public Builder setEventDateId(EventDateId eventDateId) {
            this.eventDateId = eventDateId;
            return this;
        }

        public Builder setEventBookingType(EventBookingType eventBookingType) {
            this.eventBookingType = eventBookingType;
            return this;
        }

        public Builder setPlaces(Integer places) {
            this.places = places;
            return this;
        }

        public Builder setPrice(BigDecimal price) {
            this.price = price;
            return this;
        }

        public Builder setPaymentMethod(PaymentMethod paymentMethod) {
            this.paymentMethod = paymentMethod;
            return this;
        }

        public Builder setOptionDate(LocalDate optionDate) {
            this.optionDate = optionDate;
            return this;
        }

        public Builder setCancellationDate(LocalDate cancellationDate) {
            this.cancellationDate = cancellationDate;
            return this;
        }

        public Builder setEventBookingStatus(EventBookingStatus eventBookingStatus) {
            this.eventBookingStatus = eventBookingStatus;
            return this;
        }

        public Builder setEventParticipants(List<EventParticipant> eventParticipants) {
            this.eventParticipants = eventParticipants;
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

        public EventBooking build()
        {
            List<ValidationError> errors = new ArrayList<>();

            if(eventDateId == null)
            {
                errors.add(new ValidationError("eventDateId","must not be null"));
            }

            if(eventBookingType == null)
            {
                errors.add(new ValidationError("eventBookingType","must not be null"));
            }

            if(places != null && places <= 0)
            {
                errors.add(new ValidationError("places","must be greater than 0"));
            }

            if(eventBookingType == EventBookingType.GROUP && places == null)
            {
                errors.add(new ValidationError("places","please enter the number of places"));
            }

            if(paymentMethod == null)
            {
                errors.add(new ValidationError("paymentMethod","must not be null"));
            }

            if (!errors.isEmpty()) {
                throw new DomainValidationException("EventBooking", errors);
            }

            return new EventBooking(this);
        }
    }
}
