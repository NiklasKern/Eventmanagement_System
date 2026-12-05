package at.fhv.eventmangement.domain.model;

import at.fhv.eventmangement.domain.IDs.CustomerId;
import at.fhv.eventmangement.domain.IDs.EventBookingId;
import at.fhv.eventmangement.domain.IDs.EventDateId;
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
    private Customer customer;
    private EventDate eventDate;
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

    public EventBooking(LocalDateTime updated, LocalDateTime created, List<EventParticipant> eventParticipants, EventBookingStatus eventBookingStatus, LocalDate cancellationDate, LocalDate optionDate, PaymentMethod paymentMethod, BigDecimal price, Integer places, EventBookingType eventBookingType, EventDate eventDate, Customer customer, String bookingNumber, EventBookingId id) {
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
        this.eventDate = eventDate;
        this.customer = customer;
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

    public Customer getCustomer() {
        return customer;
    }

    public EventBooking setCustomer(Customer customer) {
        this.customer = customer;
        return this;
    }

    public EventDate getEventDate() {
        return eventDate;
    }

    public EventBooking setEventDate(EventDate eventDate) {
        this.eventDate = eventDate;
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
            EventDate eventDate,
            Customer customer,
            EventBookingType bookingType,
            Integer requestedPlaces,
            int alreadyBookedPlaces,
            PaymentMethod paymentMethod)
            throws EventNotBookableException, NotEnoughPlacesException {

        Event event = eventDate.getEvent();
        event.ensureBookable();

        // Only group bookings choose the number of places
        int effectivePlaces = resolvePlaces(bookingType, requestedPlaces);
        event.ensureEnoughPlaces(alreadyBookedPlaces, effectivePlaces);

        return EventBooking.create()
                .setBookingNumber(bookingNumber)
                .setEventDate(eventDate)
                .setCustomer(customer)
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
        return this.customer != null && customerId != null && customerId.equals(this.customer.getId());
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
    public boolean isUpcoming(LocalDateTime referenceTime) {
        return isActive() && this.eventDate != null && this.eventDate.startsAfter(referenceTime);
    }

    /**
     * Creates a non-persisted preview booking used to calculate an interim invoice before checkout.
     */
    public static EventBooking createPreview(
            Event event,
            EventDateId eventDateId,
            Customer customer,
            EventBookingType bookingType,
            Integer requestedPlaces,
            PaymentMethod paymentMethod) {

        int places = bookingType == EventBookingType.GROUP
                && requestedPlaces != null && requestedPlaces > 0 ? requestedPlaces : 1;
        EventDate date = event.resolveDateOrPlaceholder(eventDateId);

        return EventBooking.create()
                .setCustomer(customer)
                .setEventDate(date)
                .setEventBookingType(bookingType)
                .setPlaces(places)
                .setPaymentMethod(paymentMethod);
    }
}