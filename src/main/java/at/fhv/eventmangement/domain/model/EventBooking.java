package at.fhv.eventmangement.domain.model;

import at.fhv.eventmangement.domain.IDs.EventBookingId;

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
}