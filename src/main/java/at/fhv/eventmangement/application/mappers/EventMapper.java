package at.fhv.eventmangement.application.mappers;

import at.fhv.eventmangement.application.dto.EventDto;
import at.fhv.eventmangement.domain.IDs.EventId;
import at.fhv.eventmangement.domain.model.Event;
import at.fhv.eventmangement.domain.model.EventCategory;
import at.fhv.eventmangement.domain.model.EventOrganizer;
import org.mapstruct.Mapping;
import org.mapstruct.Mapper;

import java.util.UUID;

@Mapper(componentModel = "spring", uses = {EventCategoryMapper.class, EventOrganizerMapper.class, EventDateMapper.class})
public interface EventMapper {
    @Mapping(target = "id", source = "event.id")
    EventDto toDto(Event event, EventCategory eventCategory, EventOrganizer eventOrganizer);

    default UUID getUUID(EventId id){
        return id == null ? null : id.id();
    }

    default EventId getId(UUID id){
        return id == null ? null : new EventId(id);
    }
}
