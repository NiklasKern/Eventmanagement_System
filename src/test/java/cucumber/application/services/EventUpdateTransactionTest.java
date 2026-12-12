package cucumber.application.services;

import at.fhv.eventmangement.application.form.EventDateForm;
import at.fhv.eventmangement.application.form.EventForm;
import at.fhv.eventmangement.application.services.impl.EventUpdateTransaction;
import at.fhv.eventmangement.domain.model.*;
import at.fhv.eventmangement.domain.repositories.EventBookingRepository;
import at.fhv.eventmangement.domain.repositories.EventCategoryRepository;
import at.fhv.eventmangement.domain.repositories.EventRepository;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class EventUpdateTransactionTest {

    private final EventRepository eventRepository = mock(EventRepository.class);
    private final EventCategoryRepository eventCategoryRepository = mock(EventCategoryRepository.class);
    private final EventBookingRepository eventBookingRepository = mock(EventBookingRepository.class);

    private final EventUpdateTransaction transaction =
            new EventUpdateTransaction(eventRepository, eventCategoryRepository, eventBookingRepository);

    private final UUID eventId = UUID.randomUUID();
    private EventCategory category;
    private EventDate date;
    private EventUpdateTransaction.Result result;
    private Exception error;

    {
        when(eventRepository.save(any(Event.class))).thenAnswer(inv -> inv.getArgument(0));
    }

    // Given

    @Given("the stored event {string} has room for {int} participants and one date")
    public void storedEventWithOneDate(String name, int maxParticipants) {
        category = EventCategory.builder().id(UUID.randomUUID()).categoryName("Hiking").build();
        date = EventDate.builder()
                .id(UUID.randomUUID())
                .startTime(LocalDateTime.now().plusDays(10))
                .endTime(LocalDateTime.now().plusDays(10).plusHours(3))
                .build();
        Event event = Event.builder()
                .id(eventId)
                .name(name)
                .maxParticipants(maxParticipants)
                .eventCategory(category)
                .eventDates(new ArrayList<>(List.of(date)))
                .build();
        date.setEvent(event);

        when(eventRepository.findById(eventId)).thenReturn(Optional.of(event));
        when(eventCategoryRepository.findById(category.getId())).thenReturn(Optional.of(category));
    }

    @Given("{int} places are booked for that date")
    public void placesBooked(int places) {
        when(eventBookingRepository.sumBookedPlaces(date.getId())).thenReturn(places);
    }

    @Given("that date has active bookings")
    public void dateHasActiveBookings() {
        when(eventBookingRepository.hasActiveBookings(date.getId())).thenReturn(true);
    }

    // When

    @When("the update transaction changes {string} to a maximum of {int} participants and keeps the date")
    public void changesMaximumAndKeepsDate(String name, int maxParticipants) {
        run(() -> result = transaction.apply(eventId, form(name, maxParticipants, List.of(keepDate()))));
    }

    @When("the update transaction replaces the date of {string} with a new date")
    public void replacesTheDate(String name) {
        EventDateForm newDate = EventDateForm.builder()
                .startTime(LocalDateTime.now().plusDays(20))
                .endTime(LocalDateTime.now().plusDays(20).plusHours(2))
                .build();
        run(() -> result = transaction.apply(eventId, form(name, 20, List.of(newDate))));
    }

    // Then

    @Then("the update is rejected with {string} and a message containing {string}")
    public void rejectedWithMessage(String exceptionName, String text) {
        rejectedWith(exceptionName);
        assertThat(error).hasMessageContaining(text);
    }

    @Then("the update is rejected with {string}")
    public void rejectedWith(String exceptionName) {
        assertThat(error).as("the update should have been rejected").isNotNull();
        assertThat(error.getClass().getSimpleName()).isEqualTo(exceptionName);
    }

    @Then("the update is not saved")
    public void updateNotSaved() {
        verify(eventRepository, never()).save(any());
    }

    @Then("the update succeeds with a maximum of {int} participants")
    public void updateSucceeds(int maxParticipants) {
        assertThat(error).as("the update should have succeeded").isNull();
        assertThat(result.event().getMaxParticipants()).isEqualTo(maxParticipants);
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

    private EventForm form(String name, int maxParticipants, List<EventDateForm> dates) {
        return EventForm.builder()
                .name(name)
                .location("Dornbirn")
                .price(new BigDecimal("25.00"))
                .minParticipants(1)
                .maxParticipants(maxParticipants)
                .eventCategoryId(category.getId())
                .eventDates(new ArrayList<>(dates))
                .build();
    }

    private EventDateForm keepDate() {
        return EventDateForm.builder()
                .id(date.getId())
                .startTime(date.getStartTime())
                .endTime(date.getEndTime())
                .build();
    }
}