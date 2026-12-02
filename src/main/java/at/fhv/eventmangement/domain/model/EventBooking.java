package at.fhv.eventmangement.domain.model;

import at.fhv.eventmangement.domain.exceptions.EventNotBookableException;
import at.fhv.eventmangement.domain.exceptions.NotEnoughPlacesException;
import java.time.LocalDateTime;
import java.util.UUID;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Getter
@SuperBuilder
@AllArgsConstructor
public class EventBooking extends BaseModel {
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
    @Builder.Default
    private List<EventParticipant> eventParticipants = new ArrayList<>();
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

        return EventBooking.builder()
                .bookingNumber(bookingNumber)
                .eventDate(eventDate)
                .customer(customer)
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
    public boolean belongsTo(UUID customerId) {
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
            UUID eventDateId,
            Customer customer,
            EventBookingType bookingType,
            Integer requestedPlaces,
            PaymentMethod paymentMethod) {

        int places = bookingType == EventBookingType.GROUP
                && requestedPlaces != null && requestedPlaces > 0 ? requestedPlaces : 1;
        EventDate date = event.resolveDateOrPlaceholder(eventDateId);

        return EventBooking.builder()
                .customer(customer)
                .eventDate(date)
                .eventBookingType(bookingType)
                .places(places)
                .paymentMethod(paymentMethod)
                .build();
    }
}