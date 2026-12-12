package cucumber.application.services;

import at.fhv.eventmangement.application.dto.EventDto;
import at.fhv.eventmangement.application.dto.EventUpdateResultDto;
import at.fhv.eventmangement.application.form.EventDateForm;
import at.fhv.eventmangement.application.form.EventForm;
import at.fhv.eventmangement.application.mappers.EventMapper;
import at.fhv.eventmangement.application.services.impl.NotificationService;
import at.fhv.eventmangement.application.services.impl.EventCancelTransaction;
import at.fhv.eventmangement.application.services.impl.EventServiceImpl;
import at.fhv.eventmangement.application.services.impl.EventUpdateTransaction;
import at.fhv.eventmangement.domain.exceptions.EventAlreadyCancelledException;
import at.fhv.eventmangement.domain.exceptions.EventAlreadyExistsException;
import at.fhv.eventmangement.domain.model.*;
import at.fhv.eventmangement.domain.repositories.EventCategoryRepository;
import at.fhv.eventmangement.domain.repositories.EventOrganizerRepository;
import at.fhv.eventmangement.domain.repositories.EventRepository;
import at.fhv.eventmangement.domain.repositories.UserAccountRepository;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.mockito.ArgumentCaptor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class EventServiceTest {

    private final EventRepository eventRepository = mock(EventRepository.class);
    private final EventCategoryRepository eventCategoryRepository = mock(EventCategoryRepository.class);
    private final EventOrganizerRepository eventOrganizerRepository = mock(EventOrganizerRepository.class);
    private final UserAccountRepository userAccountRepository = mock(UserAccountRepository.class);
    private final EventMapper eventMapper = mock(EventMapper.class);
    private final EventUpdateTransaction eventUpdateTransaction = mock(EventUpdateTransaction.class);
    private final EventCancelTransaction eventCancelTransaction = mock(EventCancelTransaction.class);
    private final NotificationService notificationService = mock(NotificationService.class);

    private final EventServiceImpl service = new EventServiceImpl(
            eventRepository, eventCategoryRepository, eventOrganizerRepository,
            eventUpdateTransaction, eventCancelTransaction, notificationService,
            userAccountRepository, eventMapper);

    private final Map<String, EventCategory> categories = new LinkedHashMap<>();
    private final Map<String, EventOrganizer> organizers = new LinkedHashMap<>();
    private final Map<String, Event> events = new LinkedHashMap<>();
    private final Map<String, Customer> customers = new LinkedHashMap<>();
    private final Map<Event, EventDto> dtos = new IdentityHashMap<>();

    private String username = "provider";
    private EventForm form;
    private Event persistedEvent;
    private Event resultEvent;
    private List<EventDto> listed;
    private EventDto added;
    private EventUpdateResultDto updateResult;
    private boolean canCreate;
    private Exception error;

    // Plumbing, not behaviour: the database gives a saved event its id,
    // and the mapper turns every event into its own DTO
    {
        when(eventRepository.save(any(Event.class))).thenAnswer(inv -> {
            Event unsaved = inv.getArgument(0);
            persistedEvent = Event.builder().id(UUID.randomUUID()).name(unsaved.getName()).build();
            return persistedEvent;
        });
        when(eventMapper.toDto(any(Event.class))).thenAnswer(inv -> dtoOf(inv.getArgument(0)));
    }

    // Given: reference data and login

    @Given("an event category {string} is available")
    public void aCategoryIsAvailable(String name) {
        EventCategory category = EventCategory.builder().id(UUID.randomUUID()).categoryName(name).build();
        categories.put(name, category);
        when(eventCategoryRepository.findById(category.getId())).thenReturn(Optional.of(category));
    }

    @Given("I am logged in as {string} with the organizer {string} and the permissions {string}")
    public void loggedIn(String user, String organizerName, String permissionList) {
        username = user;
        EnumSet<Permissions> permissions = Arrays.stream(permissionList.split(","))
                .map(String::trim)
                .map(Permissions::valueOf)
                .collect(Collectors.toCollection(() -> EnumSet.noneOf(Permissions.class)));
        Role role = Role.builder().name("Test").permissions(permissions).build();
        // "none" means: the account is not linked to an organizer
        EventOrganizer linked = "none".equals(organizerName) ? null : organizer(organizerName);
        when(userAccountRepository.findByUsername(user)).thenReturn(Optional.of(UserAccount.builder()
                .username(user)
                .enabled(true)
                .role(role)
                .organizer(linked)
                .build()));
    }

    @Given("the user {string} has no account")
    public void noAccount(String user) {
        username = user;
        when(userAccountRepository.findByUsername(user)).thenReturn(Optional.empty());
    }

    // Given: events

    @Given("the events {string} and {string} exist")
    public void twoEventsExist(String first, String second) {
        addEvent(first, null);
        addEvent(second, null);
    }

    @Given("there are no events")
    public void noEvents() {
        when(eventRepository.findAll()).thenReturn(List.of());
    }

    @Given("the event {string} belongs to the organizer {string}")
    public void eventBelongsToOrganizer(String eventName, String organizerName) {
        addEvent(eventName, organizer(organizerName));
    }

    @Given("an event named {string} already exists")
    public void eventNameTaken(String name) {
        when(eventRepository.existsByName(name)).thenReturn(true);
    }

    // Given: the event form

    @Given("I fill in the event form for {string} in the category {string}")
    public void fillInForm(String name, String categoryName) {
        // a category that is not available gets an id the repository does not know
        UUID categoryId = categories.containsKey(categoryName)
                ? categories.get(categoryName).getId() : UUID.randomUUID();
        form = EventForm.builder()
                .name(name)
                .description("A nice walk")
                .location("Dornbirn")
                .eventDates(List.of(EventDateForm.builder()
                        .startTime(LocalDateTime.now().plusDays(10))
                        .endTime(LocalDateTime.now().plusDays(10).plusHours(3))
                        .build()))
                .price(new BigDecimal("25.00"))
                .minParticipants(3)
                .maxParticipants(20)
                .eventCategoryId(categoryId)
                .build();
    }

    @Given("the event form has no description")
    public void formWithoutDescription() {
        form.setDescription(null);
    }

    @Given("the event form allows exactly {int} participants")
    public void formAllowsExactly(int participants) {
        form.setMinParticipants(participants);
        form.setMaxParticipants(participants);
    }

    @Given("the event form chooses the organizer {string}")
    public void formChoosesOrganizer(String name) {
        EventOrganizer chosen = organizer(name);
        when(eventOrganizerRepository.findById(chosen.getId())).thenReturn(Optional.of(chosen));
        form.setEventOrganizerId(chosen.getId());
    }

    // Given: what the update and cancel transactions return

    @Given("changing the event {string} affects the customers {string} and {string}")
    public void updateAffects(String eventName, String first, String second) throws Exception {
        resultEvent = Event.builder().name(eventName).build();
        when(eventUpdateTransaction.apply(events.get(eventName).getId(), form)).thenReturn(
                new EventUpdateTransaction.Result(resultEvent, List.of(customer(first), customer(second))));
    }

    @Given("changing the event {string} affects no customers")
    public void updateAffectsNobody(String eventName) throws Exception {
        resultEvent = Event.builder().name(eventName).build();
        when(eventUpdateTransaction.apply(events.get(eventName).getId(), form))
                .thenReturn(new EventUpdateTransaction.Result(resultEvent, List.of()));
    }

    @Given("changing the event {string} fails because the name is already taken")
    public void updateFails(String eventName) throws Exception {
        when(eventUpdateTransaction.apply(events.get(eventName).getId(), form))
                .thenThrow(new EventAlreadyExistsException());
    }

    @Given("cancelling the event {string} affects the customers {string} and {string}")
    public void cancelAffects(String eventName, String first, String second) throws Exception {
        resultEvent = Event.builder().name(eventName).eventStatus(EventStatus.CANCELLED).build();
        when(eventCancelTransaction.apply(events.get(eventName).getId())).thenReturn(
                new EventCancelTransaction.Result(resultEvent, List.of(customer(first), customer(second))));
    }

    @Given("cancelling the event {string} fails because it is already cancelled")
    public void cancelFails(String eventName) throws Exception {
        when(eventCancelTransaction.apply(events.get(eventName).getId()))
                .thenThrow(new EventAlreadyCancelledException());
    }

    @Given("the update notification to {string} succeeds")
    public void updateNotificationSucceeds(String name) {
        when(notificationService.notifyEventChanged(customer(name), resultEvent)).thenReturn(true);
    }

    @Given("the update notification to {string} fails")
    public void updateNotificationFails(String name) {
        when(notificationService.notifyEventChanged(customer(name), resultEvent)).thenReturn(false);
    }

    @Given("the cancellation notification to {string} succeeds")
    public void cancelNotificationSucceeds(String name) {
        when(notificationService.notifyEventCancelled(customer(name), resultEvent)).thenReturn(true);
    }

    @Given("the cancellation notification to {string} fails")
    public void cancelNotificationFails(String name) {
        when(notificationService.notifyEventCancelled(customer(name), resultEvent)).thenReturn(false);
    }

    // When

    @When("I list all events")
    public void iListAllEvents() {
        run(() -> listed = service.getAllEvents());
    }

    @When("I list my managed events")
    public void iListMyManagedEvents() {
        run(() -> listed = service.getManagedEvents(username));
    }

    @When("I add the event")
    public void iAddTheEvent() {
        run(() -> added = service.addEvent(form, username));
    }

    @When("I ask whether I can create events")
    public void iAskWhetherICanCreate() {
        run(() -> canCreate = service.canCreateEvents(username));
    }

    @When("I open the event {string} for editing")
    public void iOpenForEditing(String name) {
        run(() -> service.getEventForEdit(events.get(name).getId(), username));
    }

    @When("I update the event {string}")
    public void iUpdateTheEvent(String name) {
        run(() -> updateResult = service.updateEvent(events.get(name).getId(), form, username));
    }

    @When("I cancel the event {string}")
    public void iCancelTheEvent(String name) {
        run(() -> updateResult = service.cancelEvent(events.get(name).getId(), username));
    }

    // Then: lists

    @Then("I get the events {string} and {string} in this order")
    public void iGetTwoEvents(String first, String second) {
        assertNoError();
        assertThat(listed).containsExactly(dtoOf(events.get(first)), dtoOf(events.get(second)));
    }

    @Then("I get only the event {string}")
    public void iGetOnlyTheEvent(String name) {
        assertNoError();
        assertThat(listed).containsExactly(dtoOf(events.get(name)));
    }

    @Then("I get no events")
    public void iGetNoEvents() {
        assertNoError();
        assertThat(listed).isEmpty();
    }

    @Then("the list of all events is not read")
    public void allEventsNotRead() {
        verify(eventRepository, never()).findAll();
    }

    @Then("all events are read from the repository")
    public void allEventsRead() {
        verify(eventRepository).findAll();
    }

    // Then: the saved event

    @Then("the saved event has no id yet")
    public void savedEventHasNoId() {
        assertThat(savedEvent().getId()).as("the id is generated by the database").isNull();
    }

    @Then("the saved event has the name {string}, the description {string} and the location {string}")
    public void savedEventTexts(String name, String description, String location) {
        Event saved = savedEvent();
        assertThat(saved.getName()).isEqualTo(name);
        assertThat(saved.getDescription()).isEqualTo(description);
        assertThat(saved.getLocation()).isEqualTo(location);
    }

    @Then("the saved event has the price {bigdecimal} and allows {int} to {int} participants")
    public void savedEventNumbers(BigDecimal price, int min, int max) {
        Event saved = savedEvent();
        assertThat(saved.getPrice()).isEqualByComparingTo(price);
        assertThat(saved.getMinParticipants()).isEqualTo(min);
        assertThat(saved.getMaxParticipants()).isEqualTo(max);
    }

    @Then("the saved event has one date copied from the form and linked to the event")
    public void savedEventDate() {
        Event saved = savedEvent();
        assertThat(saved.getEventDates()).singleElement().satisfies(date -> {
            assertThat(date.getStartTime()).isEqualTo(form.getEventDates().getFirst().getStartTime());
            assertThat(date.getEndTime()).isEqualTo(form.getEventDates().getFirst().getEndTime());
            assertThat(date.getEvent()).isSameAs(saved);
        });
    }

    @Then("the saved event is active")
    public void savedEventIsActive() {
        assertThat(savedEvent().getEventStatus()).isEqualTo(EventStatus.ACTIVE);
    }

    @Then("the saved event belongs to the category {string}")
    public void savedEventCategory(String name) {
        assertThat(savedEvent().getEventCategory()).isSameAs(categories.get(name));
    }

    @Then("the saved event belongs to the organizer {string}")
    public void savedEventOrganizer(String name) {
        assertThat(savedEvent().getEventOrganizer()).isSameAs(organizers.get(name));
    }

    @Then("the saved event has an empty description")
    public void savedEventEmptyDescription() {
        assertThat(savedEvent().getDescription()).isEmpty();
    }

    @Then("the event is saved")
    public void eventIsSaved() {
        assertNoError();
        verify(eventRepository).save(any(Event.class));
    }

    @Then("the result is the DTO of the event as stored in the database")
    public void resultIsStoredEventDto() {
        assertNoError();
        assertThat(added).isSameAs(dtoOf(persistedEvent));
    }

    @Then("the chosen organizer is not looked up")
    public void chosenOrganizerNotLookedUp() {
        verify(eventOrganizerRepository, never()).findById(any());
    }

    @Then("no event is saved")
    public void noEventSaved() {
        verify(eventRepository, never()).save(any());
    }

    // Then: answers and errors

    @Then("the answer is {string}")
    public void theAnswerIs(String answer) {
        assertNoError();
        assertThat(canCreate).isEqualTo("yes".equals(answer));
    }

    @Then("the request fails with {string}")
    public void requestFailsWith(String exceptionName) {
        assertThat(error).as("the request should have failed").isNotNull();
        assertThat(error.getClass().getSimpleName()).isEqualTo(exceptionName);
    }

    @Then("the request fails with {string} and the message {string}")
    public void requestFailsWithMessage(String exceptionName, String message) {
        requestFailsWith(exceptionName);
        assertThat(error).hasMessage(message);
    }

    @Then("the message contains {string}")
    public void messageContains(String text) {
        assertThat(error).hasMessageContaining(text);
    }

    // Then: update and cancel

    @Then("the notified customers are {string}")
    public void notifiedCustomersAre(String name) {
        assertNoError();
        assertThat(updateResult.notifiedCustomers()).containsExactly(name);
    }

    @Then("no customers are listed as notified")
    public void noCustomersNotified() {
        assertNoError();
        assertThat(updateResult.notifiedCustomers()).isEmpty();
    }

    @Then("the result shows the cancelled event")
    public void resultShowsCancelledEvent() {
        assertNoError();
        assertThat(updateResult.event()).isSameAs(dtoOf(resultEvent));
    }

    @Then("no notification is sent")
    public void noNotificationSent() {
        verify(notificationService, never()).notifyEventChanged(any(), any());
        verify(notificationService, never()).notifyEventCancelled(any(), any());
    }

    @Then("the event {string} was changed")
    public void eventWasChanged(String name) throws Exception {
        verify(eventUpdateTransaction).apply(events.get(name).getId(), form);
    }

    @Then("the event {string} was not changed")
    public void eventWasNotChanged(String name) throws Exception {
        verify(eventUpdateTransaction, never()).apply(any(), any());
    }

    @Then("the event {string} was not cancelled")
    public void eventWasNotCancelled(String name) throws Exception {
        verify(eventCancelTransaction, never()).apply(any());
    }

    // Helpers

    private interface ThrowingAction {
        void run() throws Exception;
    }

    private void run(ThrowingAction action) {
        try {
            action.run();
        } catch (Exception e) {
            error = e;
        }
    }

    private void assertNoError() {
        assertThat(error).as("the action should have succeeded").isNull();
    }

    private Event savedEvent() {
        assertNoError();
        ArgumentCaptor<Event> captor = ArgumentCaptor.forClass(Event.class);
        verify(eventRepository).save(captor.capture());
        return captor.getValue();
    }

    private EventDto dtoOf(Event event) {
        return dtos.computeIfAbsent(event, e -> mock(EventDto.class));
    }

    private EventOrganizer organizer(String name) {
        // needs an id: canEdit compares organizer ids
        return organizers.computeIfAbsent(name, n -> EventOrganizer.builder()
                .id(UUID.randomUUID())
                .contactInfo(new ContactInfo(n, "Street 1", "org@test.com"))
                .build());
    }

    private Customer customer(String name) {
        return customers.computeIfAbsent(name, n -> Customer.builder()
                .id(UUID.randomUUID())
                .contactInfo(new ContactInfo(n, "Street 1", n + "@test.com"))
                .build());
    }

    private void addEvent(String name, EventOrganizer organizer) {
        Event event = Event.builder().id(UUID.randomUUID()).name(name).eventOrganizer(organizer).build();
        events.put(name, event);
        when(eventRepository.findById(event.getId())).thenReturn(Optional.of(event));
        when(eventRepository.findAll()).thenReturn(List.copyOf(events.values()));
        if (organizer != null) {
            when(eventRepository.findByEventOrganizerId(organizer.getId())).thenReturn(
                    events.values().stream().filter(e -> e.getEventOrganizer() == organizer).toList());
        }
    }
}