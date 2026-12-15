package at.fhv.eventmangement.domain.model;

import at.fhv.eventmangement.domain.IDs.CustomerId;
import at.fhv.eventmangement.domain.IDs.EventBookingId;
import at.fhv.eventmangement.domain.IDs.EventDateId;
import at.fhv.eventmangement.domain.IDs.EventId;
import at.fhv.eventmangement.domain.exceptions.EventDateNotFoundException;
import at.fhv.eventmangement.domain.exceptions.EventNotBookableException;
import at.fhv.eventmangement.domain.exceptions.NotEnoughPlacesException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import org.jilt.Builder;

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

    @Builder
    public EventBooking(LocalDateTime updated, LocalDateTime created, List<EventParticipant> eventParticipants, EventBookingStatus eventBookingStatus, LocalDate cancellationDate, LocalDate optionDate, PaymentMethod paymentMethod, BigDecimal price, Integer places, EventBookingType eventBookingType, EventId eventId, EventDateId eventDateId, CustomerId customerId, String bookingNumber, EventBookingId id) {
        this.updated = updated;
        this.created = created;
        this.eventParticipants = eventParticipants != null ? eventParticipants : new ArrayList<>();
        this.eventBookingStatus = eventBookingStatus;
        this.cancellationDate = cancellationDate;
        this.optionDate = optionDate;
        this.paymentMethod = paymentMethod;
        this.price = price;
        this.places = places;
        this.eventBookingType = eventBookingType;
        this.eventId = eventId;
        this.eventDateId = eventDateId;
        this.customerId = customerId;
        this.bookingNumber = bookingNumber;
        this.id = id;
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

        return EventBookingBuilder.eventBooking()
                .bookingNumber(bookingNumber)
                .eventId(event.getId())
                .eventDateId(eventDate.getId())
                .customerId(customerId)
                .eventBookingType(bookingType)
                .places(effectivePlaces)
                .price(event.calculatePrice(effectivePlaces))
                .paymentMethod(paymentMethod)
                .eventBookingStatus(EventBookingStatus.CONFIRMED)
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

        return EventBookingBuilder.eventBooking()
                .customerId(customerId)
                .eventId(event.getId())
                .eventDateId(eventDateId)
                .eventBookingType(bookingType)
                .places(places)
                .paymentMethod(paymentMethod)
                .build();
    }
}