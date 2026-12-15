package at.fhv.eventmangement.application.services.impl;

import at.fhv.eventmangement.domain.IDs.EventId;
import at.fhv.eventmangement.domain.IDs.CustomerId;
import at.fhv.eventmangement.domain.exceptions.EventAlreadyCancelledException;
import at.fhv.eventmangement.domain.exceptions.EventNotFoundException;
import at.fhv.eventmangement.domain.model.Customer;
import at.fhv.eventmangement.domain.model.Event;
import at.fhv.eventmangement.domain.model.EventBooking;
import at.fhv.eventmangement.domain.repositories.CustomerRepository;
import at.fhv.eventmangement.domain.repositories.EventBookingRepository;
import at.fhv.eventmangement.domain.repositories.EventRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Component
class EventCancelTransaction {

    record Result(Event event, List<Customer> customersToNotify) {
    }

    private final EventRepository eventRepository;
    private final EventBookingRepository eventBookingRepository;
    private final CustomerRepository customerRepository;

    EventCancelTransaction(EventRepository eventRepository,
                           EventBookingRepository eventBookingRepository,
                           CustomerRepository customerRepository) {
        this.eventRepository = eventRepository;
        this.eventBookingRepository = eventBookingRepository;
        this.customerRepository = customerRepository;
    }

    @Transactional(rollbackFor = Exception.class)
    public Result apply(EventId id) throws EventNotFoundException, EventAlreadyCancelledException {
        Event event = eventRepository.findById(id).orElseThrow(EventNotFoundException::new);

        event.cancel();
        Event savedEvent = eventRepository.save(event);

        Map<CustomerId, Customer> customers = new LinkedHashMap<>();
        List<EventBooking> activeBookings = eventBookingRepository.findActiveBookingsByEventId(id);

        for (EventBooking booking : activeBookings) {
            booking.cancel();
            eventBookingRepository.save(booking);
            if (booking.getCustomerId() != null) {
                customerRepository.findById(booking.getCustomerId())
                        .ifPresent(customer -> customers.putIfAbsent(customer.getId(), customer));
            }
        }

        return new Result(savedEvent, List.copyOf(customers.values()));
    }
}