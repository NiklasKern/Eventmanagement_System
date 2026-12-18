package at.fhv.eventmangement.application.services.impl;

import at.fhv.eventmangement.domain.IDs.EventCategoryId;
import at.fhv.eventmangement.domain.IDs.EventOrganizerId;
import at.fhv.eventmangement.domain.IDs.EventId;
import at.fhv.eventmangement.application.dto.EventDto;
import at.fhv.eventmangement.application.dto.EventUpdateResultDto;
import at.fhv.eventmangement.application.form.EventDateForm;
import at.fhv.eventmangement.application.form.EventForm;
import at.fhv.eventmangement.application.form.EventSearchForm;
import at.fhv.eventmangement.application.mappers.EventMapper;
import at.fhv.eventmangement.application.services.EventService;
import at.fhv.eventmangement.application.services.NotificationService;
import at.fhv.eventmangement.domain.exceptions.*;
import at.fhv.eventmangement.domain.model.*;
import at.fhv.eventmangement.domain.repositories.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.time.LocalDate;
import java.util.List;

@Validated
@Service
@Transactional(readOnly = true)
public class EventServiceImpl implements EventService {



    private final EventRepository eventRepository;
    private final EventCategoryRepository eventCategoryRepository;
    private final EventOrganizerRepository eventOrganizerRepository;
    private final EventUpdateTransaction eventUpdateTransaction;
    private final EventCancelTransaction eventCancelTransaction;
    private final NotificationService notificationService;
    private final UserAccountRepository userAccountRepository;
    private final RoleRepository roleRepository;

    private final EventMapper eventMapper;

    public EventServiceImpl(EventRepository eventRepository,
                            EventCategoryRepository eventCategoryRepository,
                            EventOrganizerRepository eventOrganizerRepository,
                            EventUpdateTransaction eventUpdateTransaction,
                            EventCancelTransaction eventCancelTransaction,
                            NotificationService notificationService,
                            UserAccountRepository userAccountRepository,
                            RoleRepository roleRepository,
                            EventMapper eventMapper) {
        this.eventRepository = eventRepository;
        this.eventCategoryRepository = eventCategoryRepository;
        this.eventOrganizerRepository = eventOrganizerRepository;
        this.eventUpdateTransaction = eventUpdateTransaction;
        this.eventCancelTransaction = eventCancelTransaction;
        this.notificationService = notificationService;
        this.userAccountRepository = userAccountRepository;
        this.roleRepository = roleRepository;
        this.eventMapper = eventMapper;
    }

    @Override
    public EventDto getEventById(EventId id) throws EventNotFoundException {
        return toEventDto(eventRepository.findById(id)
                .orElseThrow(EventNotFoundException::new));
    }

    // Runs without a surrounding transaction: the changes are committed by EventUpdateTransaction first,
    // only afterwards the customers are notified. Only successfully notified customers are returned.
    @Override
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    public EventUpdateResultDto updateEvent(EventId id, EventForm form, String username)
            throws EventNotFoundException, EventAlreadyExistsException, EventCategoryNotFoundException,
            EventDateHasBookingsException, MaxParticipantsBelowBookedPlacesException, NotEventOwnerException {

        // Check first, before anything is changed
        editableEvent(id, username);

        EventUpdateTransaction.Result result = eventUpdateTransaction.apply(id, form);
        Event saved = result.event();

        List<String> notified = result.customersToNotify().stream()
                .filter(customer -> notificationService.notifyEventChanged(customer, saved))
                .map(customer -> customer.getContactInfo().getName())
                .toList();

        return new EventUpdateResultDto(toEventDto(saved), notified);
    }

    @Override
    public List<EventDto> getActiveEvents() {
        return eventRepository.findByEventStatus(EventStatus.ACTIVE).stream().map(this::toEventDto).toList();
    }

    @Override
    public List<EventDto> getAllEvents() {
        return eventRepository.findAll().stream().map(this::toEventDto).toList();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public EventDto addEvent(EventForm eventForm, String username)
            throws EventAlreadyExistsException, EventCategoryNotFoundException, EventOrganizerNotFoundException {

        if (eventRepository.existsByName(eventForm.getName())) {
            throw new EventAlreadyExistsException();
        }

        EventCategory category = eventCategoryRepository
                .findById(new EventCategoryId(eventForm.getEventCategoryId()))
                .orElseThrow(EventCategoryNotFoundException::new);

        EventOrganizerId organizerId = organizerIdFor(account(username), eventForm.getEventOrganizerId() == null ? null : new EventOrganizerId(eventForm.getEventOrganizerId()));

        Event event = Event.builder()
                .setName(eventForm.getName())
                .setDescription(eventForm.getDescription() != null ? eventForm.getDescription() : "")
                .setLocation(eventForm.getLocation())
                .setPrice(eventForm.getPrice())
                .setMinParticipants(eventForm.getMinParticipants())
                .setMaxParticipants(eventForm.getMaxParticipants())
                .setEventStatus(EventStatus.ACTIVE)
                .setEventCategoryId(category.getId())
                .setEventOrganizerId(organizerId)
                .build();

        for (EventDateForm eventDateForm : eventForm.getEventDates()) {
            event.addDate(eventDateForm.getStartTime(), eventDateForm.getEndTime());
        }

        return toEventDto(eventRepository.save(event));
    }

    @Override
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    public EventUpdateResultDto cancelEvent(EventId id, String username)
            throws EventNotFoundException, EventAlreadyCancelledException, NotEventOwnerException {

        editableEvent(id, username);

        // excute cancellation and save to db
        EventCancelTransaction.Result result = eventCancelTransaction.apply(id);
        Event saved = result.event();

        // send event cancellation notification to customers and gather the names of those who were successfully notified
        List<String> notified = result.customersToNotify().stream()
                .filter(customer -> notificationService.notifyEventCancelled(customer, saved))
                .map(customer -> customer.getContactInfo().getName())
                .toList();

        // return rsult to controller
        return new EventUpdateResultDto(toEventDto(saved), notified);
    }

    @Override
    public List<EventDto> searchEvents(EventSearchForm searchForm) {
        return eventRepository.search(toCriteria(searchForm)).stream().map(this::toEventDto).toList();
    }

    // Organizer list: everything with EDIT_ALL_EVENTS, otherwise only the events of the own organizer
    @Override
    public List<EventDto> getManagedEvents(String username) {
        UserAccount account = account(username);
        if (account.canEditAllEvents(roleOf(account))) {
            return getAllEvents();
        }
        if (account.getOrganizerId() != null) {
            return eventRepository.findByEventOrganizerId(account.getOrganizerId())
                    .stream().map(this::toEventDto).toList();
        }
        return List.of();
    }


    // Creating needs an organizer: the own linked one, or EDIT_ALL_EVENTS to choose one in the form
    @Override
    public boolean canCreateEvents(String username) {
        return userAccountRepository.findByUsername(username)
                .map(account -> account.canCreateEvents(roleOf(account)))
                .orElse(false);
    }

    // Edit form: only open it if the user may save it afterwards
    @Override
    public EventDto getEventForEdit(EventId id, String username) throws EventNotFoundException, NotEventOwnerException {
        return toEventDto(editableEvent(id, username));
    }

    @Override
    public List<String> getEventLocation() {
        return eventRepository.findLocations(EventStatus.ACTIVE);
    }

    private static EventSearchCriteria toCriteria(EventSearchForm searchForm) {
        LocalDate firstDay = searchForm.getDateFrom();
        LocalDate lastDay = searchForm.getDateTo() != null ? searchForm.getDateTo() : searchForm.getDateFrom();

        return new EventSearchCriteria(
                blankToNull(searchForm.getText()),
                blankToNull(searchForm.getLocation()),
                searchForm.getCategoryId() == null ? null : new EventCategoryId(searchForm.getCategoryId()),
                firstDay == null ? null : firstDay.atStartOfDay(),
                lastDay == null ? null : lastDay.plusDays(1).atStartOfDay(),
                searchForm.getPriceFrom(),
                searchForm.getPriceTo(),
                EventStatus.ACTIVE);
    }

    // The logged-in user always has an account. If not, that is a bug, not a user error → unchecked
    private UserAccount account(String username) {
        return userAccountRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalStateException("No account for logged-in user " + username));
    }


    // Loads the event and checks that the user may change it
    private Event editableEvent(EventId id, String username) throws EventNotFoundException, NotEventOwnerException {
        Event event = eventRepository.findById(id).orElseThrow(EventNotFoundException::new);
        UserAccount account = account(username);
        account.ensureCanEdit(roleOf(account), event);
        return event;
    }
    // Providers always create for their own organizer.
    // Users with EDIT_ALL_EVENTS (Event Management, Admin) may choose one in the form.
    private EventOrganizerId organizerIdFor(UserAccount account, EventOrganizerId chosenOrganizerId)
            throws EventOrganizerNotFoundException {
        Role role = roleOf(account);
        EventOrganizerId chosen = null;
        if (chosenOrganizerId != null && account.canEditAllEvents(role)) {
            chosen = eventOrganizerRepository.findById(chosenOrganizerId)
                    .orElseThrow(EventOrganizerNotFoundException::new)
                    .getId();
        }
        return account.resolveOrganizerIdForEvent(role, chosen);
    }

    private Role roleOf(UserAccount account) {
        return roleRepository.findById(account.getRoleId())
                .orElseThrow(() -> new IllegalStateException("No role for account " + account.getUsername()));
    }

    private EventDto toEventDto(Event event) {
        return eventMapper.toDto(event,
                eventCategoryRepository.findById(event.getEventCategoryId()).orElse(null),
                eventOrganizerRepository.findById(event.getEventOrganizerId()).orElse(null));
    }

    private static String blankToNull(String text) {
        return text == null || text.isBlank() ? null : text.trim();
    }
}