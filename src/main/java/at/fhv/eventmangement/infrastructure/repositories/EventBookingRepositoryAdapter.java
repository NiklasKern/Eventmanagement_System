package at.fhv.eventmangement.infrastructure.repositories;

import at.fhv.eventmangement.domain.IDs.EventId;

import at.fhv.eventmangement.domain.IDs.EventDateId;

import at.fhv.eventmangement.domain.IDs.EventBookingId;

import at.fhv.eventmangement.domain.IDs.CustomerId;

import at.fhv.eventmangement.domain.model.EventBooking;
import at.fhv.eventmangement.domain.model.EventBookingStatus;
import at.fhv.eventmangement.domain.repositories.EventBookingRepository;
import at.fhv.eventmangement.infrastructure.entities.EventBookingEntity;
import at.fhv.eventmangement.infrastructure.mappers.EventBookingEntityMapper;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.Optional;

@Repository
@Transactional(readOnly = true)
public class EventBookingRepositoryAdapter implements EventBookingRepository {

    private final EventBookingJpaRepository jpa;
    private final CustomerJpaRepository customerJpa;
    private final EventDateJpaRepository eventDateJpa;
    private final EventBookingEntityMapper mapper;

    public EventBookingRepositoryAdapter(EventBookingJpaRepository jpa,
                                         CustomerJpaRepository customerJpa,
                                         EventDateJpaRepository eventDateJpa,
                                         EventBookingEntityMapper mapper) {
        this.jpa = jpa;
        this.customerJpa = customerJpa;
        this.eventDateJpa = eventDateJpa;
        this.mapper = mapper;
    }

    @Override
    @Transactional
    public EventBooking save(EventBooking eventBooking) {
        EventBookingEntity entity = mapper.toEntity(eventBooking);

        entity.setCustomer(customerJpa.getReferenceById(eventBooking.getCustomerId().id()));
        entity.setEventDate(eventDateJpa.getReferenceById(eventBooking.getEventDateId().id()));
        return mapper.toDomain(jpa.save(entity));
    }

    @Override
    public Optional<EventBooking> findById(EventBookingId id) {
        return jpa.findById(id.id()).map(mapper::toDomain);
    }

    @Override
    public boolean existsByBookingNumber(String bookingNumber) {
        return jpa.existsByBookingNumber(bookingNumber);
    }

    @Override
    public int sumBookedPlaces(EventDateId eventDateId) {
        return jpa.findByEventDateIdAndEventBookingStatusNot(eventDateId.id(), EventBookingStatus.CANCELLED)
                .stream()
                .mapToInt(EventBookingEntity::getPlaces)
                .sum();
    }

    @Override
    public boolean hasActiveBookings(EventDateId eventDateId) {
        return jpa.existsByEventDateIdAndEventBookingStatusNotIn(eventDateId.id(),
                List.of(EventBookingStatus.CANCELLED, EventBookingStatus.EXPIRED));
    }

    @Override
    public List<EventBooking> findActiveBookingsByEventId(EventId eventId) {
        return jpa.findActiveByEventId(eventId.id(), List.of(EventBookingStatus.CANCELLED, EventBookingStatus.EXPIRED))
                .stream().map(mapper::toDomain).toList();
    }

    @Override
    public List<EventBooking> findByCustomerId(CustomerId customerId) {
        return jpa.findByCustomerId(customerId.id()).stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public Optional<EventBooking> findByBookingNumber(String bookingNumber) {
        return jpa.findByBookingNumber(bookingNumber)
                .map(mapper::toDomain);
    }
}