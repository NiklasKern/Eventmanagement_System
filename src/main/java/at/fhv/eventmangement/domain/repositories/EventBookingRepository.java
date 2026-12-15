package at.fhv.eventmangement.domain.repositories;

import at.fhv.eventmangement.domain.IDs.EventId;

import at.fhv.eventmangement.domain.IDs.EventDateId;

import at.fhv.eventmangement.domain.IDs.EventBookingId;

import at.fhv.eventmangement.domain.IDs.CustomerId;

import at.fhv.eventmangement.domain.model.EventBooking;

import java.util.List;
import java.util.Optional;
import java.util.Optional;

public interface EventBookingRepository {
    boolean existsByBookingNumber(String bookingNumber);
    EventBooking save(EventBooking eventBooking);
    Optional<EventBooking> findById(EventBookingId id);
    int sumBookedPlaces(EventDateId eventDateId);
    boolean hasActiveBookings(EventDateId eventDateId);
    List<EventBooking> findActiveBookingsByEventId(EventId eventId);
    List<EventBooking> findByCustomerId(CustomerId customerId);
    Optional<EventBooking> findByBookingNumber(String bookingNumber);
}
