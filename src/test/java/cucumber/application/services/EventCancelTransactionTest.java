package cucumber.application.services;

import at.fhv.eventmangement.application.services.impl.EventCancelTransaction;
import at.fhv.eventmangement.domain.model.*;
import at.fhv.eventmangement.domain.repositories.EventBookingRepository;
import at.fhv.eventmangement.domain.repositories.EventRepository;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

public class EventCancelTransactionTest {

    private final EventRepository eventRepository = mock(EventRepository.class);
    private final EventBookingRepository eventBookingRepository = mock(EventBookingRepository.class);

    private final EventCancelTransaction transaction =
            new EventCancelTransaction(eventRepository, eventBookingRepository);

    private final Map<String, Event> events = new LinkedHashMap<>();
    private final Map<String, Customer> customers = new LinkedHashMap<>();
    private final List<EventBooking> bookings = new ArrayList<>();

    private final UUID eventId = UUID.randomUUID();
    private Event event;
    private EventCancelTransaction.Result result;
    private Exception error;

    {
        when(eventRepository.save(any(Event.class))).thenAnswer(inv -> inv.getArgument(0));
        when(eventBookingRepository.findActiveBookingsByEventId(eventId)).thenReturn(bookings);
    }

    // Given

    @Given("the stored event {string} is active")
    public void storedEventIsActive(String name) {
        store(name, EventStatus.ACTIVE);
    }

    @Given("the stored event {string} is already cancelled")
    public void storedEventIsCancelled(String name) {
        store(name, EventStatus.CANCELLED);
    }

    @Given("no event exists for the id")
    public void noEventForTheId() {
        when(eventRepository.findById(eventId)).thenReturn(Optional.empty());
    }

    @Given("the customer {string} has {int} active booking(s) for it")
    public void customerHasBookings(String name, int count) {
        for (int i = 0; i < count; i++) {
            bookings.add(EventBooking.builder().customer(customer(name)).build());
        }
    }

    // When

    @When("the cancel transaction runs for {string}")
    public void runsFor(String name) {
        run(() -> result = transaction.apply(events.get(name).getId()));
    }

    @When("the cancel transaction runs for an unknown event")
    public void runsForUnknownEvent() {
        run(() -> result = transaction.apply(eventId));
    }

    // Then: the result

    @Then("the stored event is cancelled")
    public void storedEventIsNowCancelled() {
        assertNoError();
        assertThat(result.event().getEventStatus()).isEqualTo(EventStatus.CANCELLED);
    }

    @Then("all {int} bookings are cancelled today")
    public void allBookingsCancelledToday(int count) {
        assertNoError();
        assertThat(bookings).hasSize(count).allSatisfy(booking -> {
            assertThat(booking.getEventBookingStatus()).isEqualTo(EventBookingStatus.CANCELLED);
            assertThat(booking.getCancellationDate()).isEqualTo(LocalDate.now());
        });
    }

    @Then("the customers to notify are {string} and {string}")
    public void customersToNotifyAre(String first, String second) {
        assertNoError();
        assertThat(result.customersToNotify()).containsExactly(customer(first), customer(second));
    }

    @Then("nobody is to be notified")
    public void nobodyToBeNotified() {
        assertNoError();
        assertThat(result.customersToNotify()).isEmpty();
    }

    // Then: what was saved

    @Then("the stored event is saved once")
    public void storedEventSavedOnce() {
        verify(eventRepository).save(event);
    }

    @Then("{int} bookings are saved")
    public void bookingsAreSaved(int count) {
        verify(eventBookingRepository, times(count)).save(any(EventBooking.class));
    }

    @Then("no booking is saved")
    public void noBookingSaved() {
        verify(eventBookingRepository, never()).save(any());
    }

    // Then: rejections

    @Then("it fails with {string}")
    public void itFailsWith(String exceptionName) {
        assertThat(error).as("the transaction should have failed").isNotNull();
        assertThat(error.getClass().getSimpleName()).isEqualTo(exceptionName);
    }

    @Then("the stored event is not saved")
    public void storedEventNotSaved() {
        verify(eventRepository, never()).save(any());
    }

    @Then("the bookings are not touched")
    public void bookingsNotTouched() {
        verifyNoInteractions(eventBookingRepository);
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
        assertThat(error).as("the transaction should have succeeded").isNull();
    }

    private void store(String name, EventStatus status) {
        event = Event.builder().id(eventId).name(name).eventStatus(status).build();
        events.put(name, event);
        when(eventRepository.findById(eventId)).thenReturn(Optional.of(event));
    }

    private Customer customer(String name) {
        return customers.computeIfAbsent(name, n -> Customer.builder()
                .id(UUID.randomUUID())
                .contactInfo(new ContactInfo(n, "Street 1", n.toLowerCase() + "@test.com"))
                .build());
    }
}