package at.fhv.eventmangement.application.services;

import at.fhv.eventmangement.domain.IDs.EventId;
import at.fhv.eventmangement.application.dto.EventDto;
import at.fhv.eventmangement.application.dto.EventUpdateResultDto;
import at.fhv.eventmangement.application.form.EventForm;
import at.fhv.eventmangement.application.form.EventSearchForm;
import at.fhv.eventmangement.domain.exceptions.*;
import jakarta.validation.Valid;

import java.util.List;

public interface EventService {
    List<EventDto> getAllEvents();

    List<EventDto> getActiveEvents();

    List<EventDto> searchEvents(@Valid EventSearchForm searchForm);

    List<String> getEventLocation();

    EventDto getEventById(EventId id) throws EventNotFoundException;

    List<EventDto> getManagedEvents(String username);

    boolean canCreateEvents(String username);

    EventDto addEvent(@Valid EventForm form, String username)
            throws EventAlreadyExistsException, EventCategoryNotFoundException, EventOrganizerNotFoundException;

    EventDto getEventForEdit(EventId id, String username) throws EventNotFoundException, NotEventOwnerException;
    
    EventUpdateResultDto updateEvent(EventId id, @Valid EventForm form, String username)
            throws EventNotFoundException, EventAlreadyExistsException, EventCategoryNotFoundException,
            EventDateHasBookingsException, MaxParticipantsBelowBookedPlacesException, NotEventOwnerException;

    EventUpdateResultDto cancelEvent(EventId id, String username)
            throws EventNotFoundException, EventAlreadyCancelledException, NotEventOwnerException;
}
