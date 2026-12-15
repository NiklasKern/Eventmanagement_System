package at.fhv.eventmangement.application.services.impl;

import at.fhv.eventmangement.domain.IDs.EventCategoryId;
import at.fhv.eventmangement.domain.IDs.EventId;
import at.fhv.eventmangement.domain.IDs.EventDateId;
import at.fhv.eventmangement.domain.IDs.CustomerId;
import at.fhv.eventmangement.application.form.EventDateForm;
import at.fhv.eventmangement.application.form.EventForm;
import at.fhv.eventmangement.domain.exceptions.EventAlreadyExistsException;
import at.fhv.eventmangement.domain.exceptions.EventCategoryNotFoundException;
import at.fhv.eventmangement.domain.exceptions.EventDateHasBookingsException;
import at.fhv.eventmangement.domain.exceptions.EventNotFoundException;
import at.fhv.eventmangement.domain.exceptions.MaxParticipantsBelowBookedPlacesException;
import at.fhv.eventmangement.domain.model.Customer;
import at.fhv.eventmangement.domain.model.Event;
import at.fhv.eventmangement.domain.model.EventCategory;
import at.fhv.eventmangement.domain.model.EventDate;
import at.fhv.eventmangement.domain.repositories.CustomerRepository;
import at.fhv.eventmangement.domain.repositories.EventBookingRepository;
import at.fhv.eventmangement.domain.repositories.EventCategoryRepository;
import at.fhv.eventmangement.domain.repositories.EventRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

// Database part of an event update. Kept in its own bean so the transaction is committed
// before EventServiceImpl sends any notifications (no mails for rolled back changes).
@Component
class EventUpdateTransaction {

    record Result(Event event, List<Customer> customersToNotify) {
    }

    private final EventRepository eventRepository;
    private final EventCategoryRepository eventCategoryRepository;
    private final EventBookingRepository eventBookingRepository;
    private final CustomerRepository customerRepository;

    EventUpdateTransaction(EventRepository eventRepository,
                           EventCategoryRepository eventCategoryRepository,
                           EventBookingRepository eventBookingRepository,
                           CustomerRepository customerRepository) {
        this.eventRepository = eventRepository;
        this.eventCategoryRepository = eventCategoryRepository;
        this.eventBookingRepository = eventBookingRepository;
        this.customerRepository = customerRepository;
    }

    @Transactional(rollbackFor = Exception.class)
    public Result apply(EventId id, EventForm form)
            throws EventNotFoundException, EventAlreadyExistsException, EventCategoryNotFoundException,
            EventDateHasBookingsException, MaxParticipantsBelowBookedPlacesException {

        Event event = eventRepository.findById(id).orElseThrow(EventNotFoundException::new);

        String name = form.getName().trim();
        if (!event.hasName(name) && eventRepository.existsByName(name)) {
            throw new EventAlreadyExistsException();
        }

        EventCategory category = eventCategoryRepository.findById(new EventCategoryId(form.getEventCategoryId()))
                .orElseThrow(EventCategoryNotFoundException::new);

        Map<EventDateId, EventDate> existing = event.getEventDates().stream()
                .collect(Collectors.toMap(EventDate::getId, Function.identity()));

        List<EventDate> updatedDates = new ArrayList<>();
        for (EventDateForm dateForm : form.getEventDates()) {
            EventDate date = dateForm.getId() == null ? null : existing.remove(new EventDateId(dateForm.getId()));
            if (date != null) {
                // Bookings are counted per date, so every kept date must still fit its booked places
                int booked = eventBookingRepository.sumBookedPlaces(date.getId());
                date.ensureFitsMaxParticipants(form.getMaxParticipants(), booked);
                date.reschedule(dateForm.getStartTime(), dateForm.getEndTime());
                updatedDates.add(date);
            } else {
                updatedDates.add(event.createDate(dateForm.getStartTime(), dateForm.getEndTime()));
            }
        }

        // Dates left in "existing" were removed in the form
        for (EventDate removed : existing.values()) {
            removed.ensureRemovable(eventBookingRepository.hasActiveBookings(removed.getId()));
        }

        event.updateDetails(
                name,
                form.getDescription(),
                form.getLocation(),
                form.getPrice(),
                form.getMinParticipants(),
                form.getMaxParticipants(),
                category.getId(),
                updatedDates
        );

        Event saved = eventRepository.save(event);

        // Every customer with an active booking, each only once
        Map<CustomerId, Customer> customers = new LinkedHashMap<>();
        eventBookingRepository.findActiveBookingsByEventId(id)
                .forEach(b -> customerRepository.findById(b.getCustomerId())
                        .ifPresent(customer -> customers.putIfAbsent(customer.getId(), customer)));

        return new Result(saved, List.copyOf(customers.values()));
    }
}
