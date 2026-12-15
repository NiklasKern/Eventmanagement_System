package at.fhv.eventmangement.application.mappers;

import at.fhv.eventmangement.application.dto.ContactInfoDto;
import at.fhv.eventmangement.application.dto.EventDateDto;
import at.fhv.eventmangement.application.dto.EventDto;
import at.fhv.eventmangement.domain.IDs.EventId;
import at.fhv.eventmangement.domain.model.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Domain model -> DTO mapping.
 */
@SpringJUnitConfig(classes = {EventMapperImpl.class, EventCategoryMapperImpl.class, EventOrganizerMapperImpl.class,
        ContactInfoMapperImpl.class, EventDateMapperImpl.class})
class EventMapperTest {

    @Autowired
    private EventMapper eventMapper;

    @Test
    void toDto_copiesAllFieldsAndNestedObjects() {
        LocalDateTime now = LocalDateTime.now();
        EventCategory category = EventCategory.create().setCategoryName("Hiking");
        EventOrganizer organizer = EventOrganizer.create().setContactInfo(new ContactInfo("Alpine Club", "Street 1", "a@b.at"));
        Event event = Event.create()
                .setId(new EventId(UUID.randomUUID()))
                .setName("Summer Hike")
                .setDescription("A nice walk")
                .setLocation("Dornbirn")
                .setPrice(new BigDecimal("25.00"))
                .setMinParticipants(3)
                .setMaxParticipants(20)
                .setEventDates(List.of(EventDate.create()
                        .setStartTime(now.plusDays(10))
                        .setEndTime(now.plusDays(10).plusHours(3))
                ))
                .setEventStatus(EventStatus.ACTIVE)
                .setEventCategory(category)
                .setEventOrganizer(organizer)
                .setCreated(now)
                .setUpdated(now);

        EventDto dto = eventMapper.toDto(event);

        assertThat(dto.id()).isEqualTo(event.getId());
        assertThat(dto.name()).isEqualTo("Summer Hike");
        assertThat(dto.description()).isEqualTo("A nice walk");
        assertThat(dto.location()).isEqualTo("Dornbirn");
        assertThat(dto.price()).isEqualByComparingTo("25.00");
        assertThat(dto.minParticipants()).isEqualTo(3);
        assertThat(dto.maxParticipants()).isEqualTo(20);
        assertThat(dto.eventDates()).isEqualTo(List.of(new EventDateDto(
                null,
                now.plusDays(10),
                now.plusDays(10).plusHours(3)
        )));
        assertThat(dto.eventCategory().id()).isEqualTo(category.getId());
        assertThat(dto.eventCategory().categoryName()).isEqualTo("Hiking");
        assertThat(dto.eventOrganizer().id()).isEqualTo(organizer.getId());
        assertThat(dto.eventOrganizer().contactInfo()).isEqualTo(new ContactInfoDto("Alpine Club", "Street 1", "a@b.at"));
    }

    @Test
    void toDto_turnsStatusEnumIntoPlainString() {
        Event event = Event.create().setName("X").setEventStatus(EventStatus.INACTIVE);

        assertThat(eventMapper.toDto(event).eventStatus()).isEqualTo("INACTIVE");
    }

    @Test
    void toDto_handlesMissingRelations() {
        Event event = Event.create().setName("X");

        EventDto dto = eventMapper.toDto(event);

        assertThat(dto.eventCategory()).isNull();
        assertThat(dto.eventOrganizer()).isNull();
        assertThat(dto.eventStatus()).isNull();
    }
}
