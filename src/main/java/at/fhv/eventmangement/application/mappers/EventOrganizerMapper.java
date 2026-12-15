package at.fhv.eventmangement.application.mappers;

import at.fhv.eventmangement.application.dto.EventOrganizerDto;
import at.fhv.eventmangement.domain.IDs.EventOrganizerId;
import at.fhv.eventmangement.domain.model.EventOrganizer;
import org.mapstruct.Mapper;

import java.util.UUID;

@Mapper(componentModel = "spring", uses = {ContactInfoMapper.class})
public interface EventOrganizerMapper {
    EventOrganizerDto toDto(EventOrganizer eventOrganizer);

    default UUID getUUID(EventOrganizerId id){
        return id == null ? null : id.id();
    }

    default EventOrganizerId getId(UUID id){
        return id == null ? null : new EventOrganizerId(id);
    }
}
