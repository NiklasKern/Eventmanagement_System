package at.fhv.eventmangement.application.mappers;

import at.fhv.eventmangement.application.dto.EventParticipantDto;
import at.fhv.eventmangement.domain.IDs.EventParticipantId;
import at.fhv.eventmangement.domain.model.Customer;
import at.fhv.eventmangement.domain.model.EventParticipant;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.UUID;

@Mapper(componentModel = "spring", uses = {CustomerMapper.class})
public interface EventParticipantMapper {
    @Mapping(target = "eventBooking", ignore = true)
    @Mapping(target = "customerId", source = "customer.id")
    @Mapping(target = "created", ignore = true)
    @Mapping(target = "updated", ignore = true)
    EventParticipant fromDto(EventParticipantDto eventParticipantDto);
    @Mapping(target = "id", source = "eventParticipant.id")
    EventParticipantDto toDto(EventParticipant eventParticipant, Customer customer);

    default UUID getUUID(EventParticipantId id){
        return id == null ? null : id.id();
    }

    default EventParticipantId getId(UUID id){
        return id == null ? null : new EventParticipantId(id);
    }
}
