package at.fhv.eventmangement.application.mappers;

import at.fhv.eventmangement.application.dto.EventDto;
import at.fhv.eventmangement.domain.IDs.EventId;
import at.fhv.eventmangement.domain.model.Event;
import org.mapstruct.Mapper;

import java.util.UUID;

@Mapper(componentModel = "spring", uses = {EventCategoryMapper.class, EventOrganizerMapper.class, EventDateMapper.class})
public interface EventMapper {
    EventDto toDto(Event event);

    default UUID getUUID(EventId id){
        return id == null ? null : id.id();
    }

    default EventId getId(UUID id){
        return id == null ? null : new EventId(id);
    }
}
