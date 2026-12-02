package at.fhv.eventmangement.application.mappers;

import at.fhv.eventmangement.application.dto.EventDateDto;
import at.fhv.eventmangement.domain.IDs.EventDateId;
import at.fhv.eventmangement.domain.model.EventDate;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.UUID;

@Mapper(componentModel = "spring")
public interface EventDateMapper {
    @Mapping(target = "event", ignore = true)
    @Mapping(target = "created", ignore = true)
    @Mapping(target = "updated", ignore = true)
    EventDate fromDto(EventDateDto eventDateDto);
    EventDateDto toDto(EventDate eventDate);

    default UUID getUUID(EventDateId id){
        return id == null ? null : id.id();
    }

    default EventDateId getId(UUID id){
        return id == null ? null : new EventDateId(id);
    }
}
