package at.fhv.eventmangement.infrastructure.mappers;

import at.fhv.eventmangement.domain.IDs.EventParticipantId;
import at.fhv.eventmangement.domain.model.EventParticipant;
import at.fhv.eventmangement.infrastructure.entities.EventParticipantEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.UUID;

@Mapper(componentModel = "spring", uses = {CustomerEntityMapper.class})
public interface EventParticipantEntityMapper {
    @Mapping(target = "eventBooking", ignore = true)
    @Mapping(target = "customerId", source = "customer.id")
    EventParticipant toDomain(EventParticipantEntity entity);

    @Mapping(target = "eventBooking", ignore = true)
    @Mapping(target = "customer", ignore = true)
    EventParticipantEntity toEntity(EventParticipant domain);

    default UUID getUUID(EventParticipantId id){
        return id == null ? null : id.id();
    }

    default EventParticipantId getId(UUID id){
        return id == null ? null : new EventParticipantId(id);
    }
}
