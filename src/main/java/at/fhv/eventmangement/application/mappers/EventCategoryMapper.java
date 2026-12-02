package at.fhv.eventmangement.application.mappers;

import at.fhv.eventmangement.application.dto.EventCategoryDto;
import at.fhv.eventmangement.domain.IDs.EventCategoryId;
import at.fhv.eventmangement.domain.model.EventCategory;
import org.mapstruct.Mapper;

import java.util.UUID;

@Mapper(componentModel = "spring")
public interface EventCategoryMapper {
    EventCategoryDto toDto(EventCategory eventCategory);

    default UUID getUUID(EventCategoryId id){
        return id == null ? null : id.id();
    }

    default EventCategoryId getId(UUID id){
        return id == null ? null : new EventCategoryId(id);
    }
}
