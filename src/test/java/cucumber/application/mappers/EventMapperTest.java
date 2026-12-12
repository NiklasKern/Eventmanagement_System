package cucumber.application.mappers;

import at.fhv.eventmangement.application.dto.ContactInfoDto;
import at.fhv.eventmangement.application.dto.EventDateDto;
import at.fhv.eventmangement.application.dto.EventDto;
import at.fhv.eventmangement.application.mappers.EventMapper;
import at.fhv.eventmangement.domain.model.ContactInfo;
import at.fhv.eventmangement.domain.model.Event;
import at.fhv.eventmangement.domain.model.EventCategory;
import at.fhv.eventmangement.domain.model.EventDate;
import at.fhv.eventmangement.domain.model.EventOrganizer;
import at.fhv.eventmangement.domain.model.EventStatus;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

public class EventMapperTest {
    @Autowired
    private EventMapper eventMapper;

    private final LocalDateTime now = LocalDateTime.now();
    private final UUID eventId = UUID.randomUUID();

    private String name;
    private String description;
    private String location;
    private BigDecimal price;
    private int minParticipants;
    private int maxParticipants;
    private EventStatus status;
    private EventCategory category;
    private EventOrganizer organizer;
    private final List<EventDate> dates = new ArrayList<>();

    private EventDto dto;

    // Given

    @Given("the event {string} in {string}, described as {string}, costs {bigdecimal} for {int} to {int} participants")
    public void theEvent(String name, String location, String description, BigDecimal price, int min, int max) {
        this.name = name;
        this.location = location;
        this.description = description;
        this.price = price;
        this.minParticipants = min;
        this.maxParticipants = max;
    }

    @Given("the event has the status {string}")
    public void theEventHasStatus(String status) {
        this.status = EventStatus.valueOf(status);
    }

    @Given("the event is in the category {string}")
    public void theEventIsInCategory(String categoryName) {
        category = EventCategory.builder().id(UUID.randomUUID()).categoryName(categoryName).build();
    }

    @Given("the event is organized by {string}, address {string}, email {string}")
    public void theEventIsOrganizedBy(String organizerName, String address, String email) {
        organizer = EventOrganizer.builder()
                .id(UUID.randomUUID())
                .contactInfo(new ContactInfo(organizerName, address, email))
                .build();
    }

    @Given("the event has one date starting in {int} days and lasting {int} hours")
    public void theEventHasOneDate(int daysAhead, int hours) {
        dates.add(EventDate.builder()
                .startTime(now.plusDays(daysAhead))
                .endTime(now.plusDays(daysAhead).plusHours(hours))
                .build());
    }

    @Given("an event named {string} with the status {string}")
    public void eventWithStatus(String name, String status) {
        this.name = name;
        this.status = EventStatus.valueOf(status);
    }

    @Given("an event named {string} without status, category or organizer")
    public void eventWithoutRelations(String name) {
        this.name = name;
    }

    // When

    @When("the event is mapped to a DTO")
    public void theEventIsMapped() {
        Event event = Event.builder()
                .id(eventId)
                .name(name)
                .description(description)
                .location(location)
                .price(price)
                .minParticipants(minParticipants)
                .maxParticipants(maxParticipants)
                .eventDates(new ArrayList<>(dates))
                .eventStatus(status)
                .eventCategory(category)
                .eventOrganizer(organizer)
                .created(now)
                .updated(now)
                .build();
        dto = eventMapper.toDto(event);
    }

    // Then: the plain fields

    @Then("the DTO has the id of the event")
    public void dtoHasId() {
        assertThat(dto.id()).isEqualTo(eventId);
    }

    @Then("the DTO has the name {string}, the description {string} and the location {string}")
    public void dtoTexts(String name, String description, String location) {
        assertThat(dto.name()).isEqualTo(name);
        assertThat(dto.description()).isEqualTo(description);
        assertThat(dto.location()).isEqualTo(location);
    }

    @Then("the DTO has the price {bigdecimal} and allows {int} to {int} participants")
    public void dtoNumbers(BigDecimal price, int min, int max) {
        assertThat(dto.price()).isEqualByComparingTo(price);
        assertThat(dto.minParticipants()).isEqualTo(min);
        assertThat(dto.maxParticipants()).isEqualTo(max);
    }

    @Then("the DTO has the status {string}")
    public void dtoStatus(String status) {
        assertThat(dto.eventStatus()).isEqualTo(status);
    }

    // Then: the nested objects

    @Then("the DTO has one date starting in {int} days and lasting {int} hours")
    public void dtoDate(int daysAhead, int hours) {
        assertThat(dto.eventDates()).isEqualTo(List.of(new EventDateDto(
                null,
                now.plusDays(daysAhead),
                now.plusDays(daysAhead).plusHours(hours))));
    }

    @Then("the DTO has the category {string} with the id of the category")
    public void dtoCategory(String categoryName) {
        assertThat(dto.eventCategory().id()).isEqualTo(category.getId());
        assertThat(dto.eventCategory().categoryName()).isEqualTo(categoryName);
    }

    @Then("the DTO has the organizer {string}, address {string}, email {string} with the id of the organizer")
    public void dtoOrganizer(String organizerName, String address, String email) {
        assertThat(dto.eventOrganizer().id()).isEqualTo(organizer.getId());
        assertThat(dto.eventOrganizer().contactInfo()).isEqualTo(new ContactInfoDto(organizerName, address, email));
    }

    @Then("the DTO has no category, no organizer and no status")
    public void dtoHasNoRelations() {
        assertThat(dto.eventCategory()).isNull();
        assertThat(dto.eventOrganizer()).isNull();
        assertThat(dto.eventStatus()).isNull();
    }
}