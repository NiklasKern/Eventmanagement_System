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

    public static EventBooking create() {
        return new EventBooking();
    }

    public EventBooking(){
    }

    public EventBooking(LocalDateTime updated, LocalDateTime created, List<EventParticipant> eventParticipants, EventBookingStatus eventBookingStatus, LocalDate cancellationDate, LocalDate optionDate, PaymentMethod paymentMethod, BigDecimal price, Integer places, EventBookingType eventBookingType, EventId eventId, EventDateId eventDateId, CustomerId customerId, String bookingNumber, EventBookingId id) {
        this.updated = updated;
        this.created = created;
        this.eventParticipants = eventParticipants;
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

    public EventBooking setId(EventBookingId id) {
        this.id = id;
        return this;
    }

    public LocalDate getCancellationDate() {
        return cancellationDate;
    }

    public EventBooking setCancellationDate(LocalDate cancellationDate) {
        this.cancellationDate = cancellationDate;
        return this;
    }

    public String getBookingNumber() {
        return bookingNumber;
    }

    public EventBooking setBookingNumber(String bookingNumber) {
        this.bookingNumber = bookingNumber;
        return this;
    }

    public CustomerId getCustomerId() {
        return customerId;
    }

    public EventBooking setCustomerId(CustomerId customerId) {
        this.customerId = customerId;
        return this;
    }

    public EventId getEventId() {
        return eventId;
    }

    public EventBooking setEventId(EventId eventId) {
        this.eventId = eventId;
        return this;
    }

    public EventDateId getEventDateId() {
        return eventDateId;
    }

    public EventBooking setEventDateId(EventDateId eventDateId) {
        this.eventDateId = eventDateId;
        return this;
    }

    public EventBookingType getEventBookingType() {
        return eventBookingType;
    }

    public EventBooking setEventBookingType(EventBookingType eventBookingType) {
        this.eventBookingType = eventBookingType;
        return this;
    }

    public Integer getPlaces() {
        return places;
    }

    public EventBooking setPlaces(Integer places) {
        this.places = places;
        return this;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public EventBooking setPrice(BigDecimal price) {
        this.price = price;
        return this;
    }

    public PaymentMethod getPaymentMethod() {
        return paymentMethod;
    }

    public EventBooking setPaymentMethod(PaymentMethod paymentMethod) {
        this.paymentMethod = paymentMethod;
        return this;
    }

    public LocalDate getOptionDate() {
        return optionDate;
    }

    public EventBooking setOptionDate(LocalDate optionDate) {
        this.optionDate = optionDate;
        return this;
    }

    public EventBookingStatus getEventBookingStatus() {
        return eventBookingStatus;
    }

    public EventBooking setEventBookingStatus(EventBookingStatus eventBookingStatus) {
        this.eventBookingStatus = eventBookingStatus;
        return this;
    }

    public List<EventParticipant> getEventParticipants() {
        return eventParticipants;
    }

    public EventBooking setEventParticipants(List<EventParticipant> eventParticipants) {
        this.eventParticipants = eventParticipants;
        return this;
    }

    public LocalDateTime getCreated() {
        return created;
    }

    public EventBooking setCreated(LocalDateTime created) {
        this.created = created;
        return this;
    }

    public LocalDateTime getUpdated() {
        return updated;
    }

    public EventBooking setUpdated(LocalDateTime updated) {
        this.updated = updated;
        return this;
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

        return EventBooking.create()
                .setBookingNumber(bookingNumber)
                .setEventId(event.getId())
                .setEventDateId(eventDate.getId())
                .setCustomerId(customerId)
                .setEventBookingType(bookingType)
                .setPlaces(effectivePlaces)
                .setPrice(event.calculatePrice(effectivePlaces))
                .setPaymentMethod(paymentMethod)
                .setEventBookingStatus(EventBookingStatus.CONFIRMED);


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

        return EventBooking.create()
                .setCustomerId(customerId)
                .setEventId(event.getId())
                .setEventDateId(eventDateId)
                .setEventBookingType(bookingType)
                .setPlaces(places)
                .setPaymentMethod(paymentMethod);
    }
}