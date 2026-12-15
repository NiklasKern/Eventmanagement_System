package at.fhv.eventmangement.application.services;

import at.fhv.eventmangement.domain.IDs.EventId;
import at.fhv.eventmangement.application.dto.EventBookingDto;
import at.fhv.eventmangement.domain.exceptions.CustomerNotFoundException;
import at.fhv.eventmangement.domain.exceptions.EventDateNotFoundException;
import at.fhv.eventmangement.domain.exceptions.EventNotBookableException;
import at.fhv.eventmangement.domain.exceptions.NotEnoughPlacesException;
import at.fhv.eventmangement.application.form.EventBookingForm;

import java.util.List;
import java.util.Optional;

public interface EventBookingService {
    EventBookingDto book(EventId id, EventBookingForm form, String username)
            throws EventDateNotFoundException, EventNotBookableException, NotEnoughPlacesException, CustomerNotFoundException;

    List<String> getBookingTypes();

    List<String> getPaymentMethods();

    List<EventBookingDto> getBookingsForCurrentCustomer(String username) throws CustomerNotFoundException;

    Optional<EventBookingDto> getBookingByNumber(String bookingNumber, String username) throws CustomerNotFoundException;

    Optional<EventBookingDto> getNextBookingForCurrentCustomer(String username) throws CustomerNotFoundException;}