package at.fhv.eventmangement.infrastructure.mappers;

import at.fhv.eventmangement.domain.IDs.EventCategoryId;
import at.fhv.eventmangement.domain.IDs.EventId;
import at.fhv.eventmangement.domain.IDs.EventOrganizerId;
import at.fhv.eventmangement.domain.model.ContactInfo;
import at.fhv.eventmangement.domain.model.Event;
import at.fhv.eventmangement.domain.model.EventCategory;
import at.fhv.eventmangement.domain.model.EventDate;
import at.fhv.eventmangement.domain.model.EventOrganizer;
import at.fhv.eventmangement.domain.model.EventStatus;
import at.fhv.eventmangement.infrastructure.entities.ContactInfoEmbeddable;
import at.fhv.eventmangement.infrastructure.entities.EventCategoryEntity;
import at.fhv.eventmangement.infrastructure.entities.EventDateEntity;
import at.fhv.eventmangement.infrastructure.entities.EventEntity;
import at.fhv.eventmangement.infrastructure.entities.EventOrganizerEntity;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

// Entity <-> domain model mapping

@SpringJUnitConfig(classes = {
        EventEntityMapperImpl.class,
        EventCategoryEntityMapperImpl.class,
        EventOrganizerEntityMapperImpl.class})
class EventEntityMapperTest {

    @Autowired
    private EventEntityMapper eventMapper;
    @Autowired
    private EventCategoryEntityMapper categoryMapper;
    @Autowired
    private EventOrganizerEntityMapper organizerMapper;

    private final LocalDateTime now = LocalDateTime.now();

    @Test
    void toDomain_copiesAllFieldsIncludingRelations() {
        EventCategoryEntity category = EventCategoryEntity.builder()
                .id(UUID.randomUUID()).categoryName("Hiking").created(now).updated(now).build();
        EventOrganizerEntity organizer = EventOrganizerEntity.builder()
                .id(UUID.randomUUID())
                .contactInfo(new ContactInfoEmbeddable("Alpine Club", "Street 1", "a@b.at"))
                .created(now).updated(now).build();
        EventDateEntity date = EventDateEntity.builder()
                .id(UUID.randomUUID())
                .startTime(now.plusDays(10))
                .endTime(now.plusDays(10).plusHours(3))
                .build();
        EventEntity entity = EventEntity.builder()
                .id(UUID.randomUUID())
                .name("Summer Hike")
                .description("A nice walk")
                .location("Dornbirn")
                .price(new BigDecimal("25.00"))
                .minParticipants(3)
                .maxParticipants(20)
                .eventDates(List.of(date))
                .eventStatus(EventStatus.ACTIVE)
                .eventCategory(category)
                .eventOrganizer(organizer)
                .created(now)
                .updated(now)
                .build();

        Event event = eventMapper.toDomain(entity);

        assertThat(event.getId().id()).isEqualTo(entity.getId());
        assertThat(event.getName()).isEqualTo("Summer Hike");
        assertThat(event.getDescription()).isEqualTo("A nice walk");
        assertThat(event.getLocation()).isEqualTo("Dornbirn");
        assertThat(event.getPrice()).isEqualByComparingTo("25.00");
        assertThat(event.getMinParticipants()).isEqualTo(3);
        assertThat(event.getMaxParticipants()).isEqualTo(20);
        assertThat(event.getEventDates()).singleElement().satisfies(d -> {
            assertThat(d.getId().id()).isEqualTo(date.getId());
            assertThat(d.getStartTime()).isEqualTo(date.getStartTime());
            assertThat(d.getEndTime()).isEqualTo(date.getEndTime());
        });
        assertThat(event.getEventStatus()).isEqualTo(EventStatus.ACTIVE);
        assertThat(event.getCreated()).isEqualTo(now);
        assertThat(event.getUpdated()).isEqualTo(now);
        assertThat(event.getEventCategory().getId().id()).isEqualTo(category.getId());
        assertThat(event.getEventCategory().getCategoryName()).isEqualTo("Hiking");
        assertThat(event.getEventOrganizer().getId().id()).isEqualTo(organizer.getId());
        assertThat(event.getEventOrganizer().getContactInfo().getName()).isEqualTo("Alpine Club");
    }

    @Test
    void toEntity_copiesFieldsButLeavesRelationsToTheAdapter() {
        Event event = Event.create()
                .setId(new EventId(UUID.randomUUID()))
                .setName("Summer Hike")
                .setLocation("Dornbirn")
                .setPrice(new BigDecimal("25.00"))
                .setMinParticipants(3)
                .setMaxParticipants(20)
                .setEventDates(List.of(EventDate.create()
                        .setStartTime(now.plusDays(10))
                        .setEndTime(now.plusDays(10).plusHours(3))))
                .setEventStatus(EventStatus.ACTIVE)
                .setEventCategory(category())
                .setEventOrganizer(organizer())
                .setCreated(now)
                .setUpdated(now);

        EventEntity entity = eventMapper.toEntity(event);

        assertThat(entity.getId()).isEqualTo(event.getId().id());
        assertThat(entity.getName()).isEqualTo("Summer Hike");
        assertThat(entity.getEventStatus()).isEqualTo(EventStatus.ACTIVE);
        assertThat(entity.getCreated()).isEqualTo(now);
        assertThat(entity.getEventDates()).singleElement().satisfies(d -> {
            assertThat(d.getStartTime()).isEqualTo(now.plusDays(10));
            assertThat(d.getEvent()).as("back-reference set by @AfterMapping").isSameAs(entity);
        });
        // Relations are set by EventRepositoryAdapter via getReferenceById, never by the mapper
        assertThat(entity.getEventCategory()).isNull();
        assertThat(entity.getEventOrganizer()).isNull();
    }

    @Test
    void category_roundTripKeepsAllFields() {
        EventCategory category = category();

        EventCategory back = categoryMapper.toDomain(categoryMapper.toEntity(category));

        assertThat(back).usingRecursiveComparison().isEqualTo(category);
    }

    @Test
    void organizer_roundTripKeepsAllFields() {
        EventOrganizer organizer = organizer();

        EventOrganizer back = organizerMapper.toDomain(organizerMapper.toEntity(organizer));

        assertThat(back).usingRecursiveComparison().isEqualTo(organizer);
    }

    private EventCategory category() {
        return EventCategory.create()
                .setId(new EventCategoryId(UUID.randomUUID())).setCategoryName("Hiking").setCreated(now).setUpdated(now);
    }

    private EventOrganizer organizer() {
        return EventOrganizer.create()
                .setId(new EventOrganizerId(UUID.randomUUID()))
                .setContactInfo(new ContactInfo("Alpine Club", "Street 1", "a@b.at"))
                .setCreated(now).setUpdated(now);
    }
}
