package at.fhv.eventmangement.infrastructure.mappers;

import at.fhv.eventmangement.domain.IDs.EventDateId;
import at.fhv.eventmangement.domain.IDs.EventId;
import at.fhv.eventmangement.domain.model.Event;
import at.fhv.eventmangement.domain.model.EventDate;
import at.fhv.eventmangement.infrastructure.entities.EventDateEntity;
import at.fhv.eventmangement.infrastructure.entities.EventEntity;
import org.mapstruct.AfterMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import java.util.UUID;

@Mapper(componentModel = "spring",uses = {EventOrganizerEntityMapper.class, EventCategoryEntityMapper.class})
public interface EventEntityMapper {
    @Mapping(target = "eventCategoryId", source = "eventCategory.id")
    @Mapping(target = "eventOrganizerId", source = "eventOrganizer.id")
    Event toDomain(EventEntity entity);

    @Mapping(target = "eventCategory", ignore = true)
    @Mapping(target = "eventOrganizer", ignore = true)
    EventEntity toEntity(Event domain);

    EventDate toDomain(EventDateEntity entity);

    @Mapping(target = "event", ignore = true)
    EventDateEntity toEntity(EventDate domain);

    @AfterMapping
    default void linkEventDates(@MappingTarget EventEntity event) {
        if (event.getEventDates() != null) {
            event.getEventDates().forEach(date -> date.setEvent(event));
        }
    }

    default UUID getUUID(EventId id){
        return id == null ? null : id.id();
    }

    default EventId getId(UUID id){
        return id == null ? null : new EventId(id);
    }

    default UUID getUUID(EventDateId id){
        return id == null ? null : id.id();
    }

    default EventDateId getEventDateId(UUID id){
        return id == null ? null : new EventDateId(id);
    }
}
