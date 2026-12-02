package at.fhv.eventmangement.infrastructure.mappers;

import at.fhv.eventmangement.domain.IDs.EventOrganizerId;
import at.fhv.eventmangement.domain.model.EventOrganizer;
import at.fhv.eventmangement.infrastructure.entities.EventOrganizerEntity;
import org.mapstruct.Mapper;

import java.util.UUID;

@Mapper(componentModel = "spring")
public interface EventOrganizerEntityMapper {
    EventOrganizer toDomain(EventOrganizerEntity entity);
    EventOrganizerEntity toEntity(EventOrganizer domain);

    default UUID getUUID(EventOrganizerId id){
        return id == null ? null : id.id();
    }

    default EventOrganizerId getId(UUID id){
        return id == null ? null : new EventOrganizerId(id);
    }
}
