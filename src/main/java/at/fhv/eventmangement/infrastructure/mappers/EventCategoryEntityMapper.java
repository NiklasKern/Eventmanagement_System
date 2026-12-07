package at.fhv.eventmangement.infrastructure.mappers;

import at.fhv.eventmangement.domain.IDs.EventCategoryId;
import at.fhv.eventmangement.domain.model.EventCategory;
import at.fhv.eventmangement.infrastructure.entities.EventCategoryEntity;
import org.mapstruct.Mapper;

import java.util.UUID;

@Mapper(componentModel = "spring")
public interface EventCategoryEntityMapper {
    EventCategory toDomain(EventCategoryEntity entity);
    EventCategoryEntity toEntity(EventCategory domain);

    default UUID getUUID(EventCategoryId id){
        return id == null ? null : id.id();
    }

    default EventCategoryId getId(UUID id){
        return id == null ? null : new EventCategoryId(id);
    }
}
