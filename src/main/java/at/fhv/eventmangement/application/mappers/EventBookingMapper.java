package at.fhv.eventmangement.application.mappers;

import at.fhv.eventmangement.application.dto.EventBookingDto;
import at.fhv.eventmangement.domain.IDs.EventBookingId;
import at.fhv.eventmangement.domain.model.EventBooking;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.UUID;

@Mapper(componentModel = "spring", uses = {CustomerMapper.class, EventDateMapper.class,EventParticipantMapper.class})
public interface EventBookingMapper {
    @Mapping(target = "created", ignore = true)
    @Mapping(target = "updated", ignore = true)
    EventBooking fromDto(EventBookingDto eventBookingDto);
    EventBookingDto toDto(EventBooking eventBooking);

    default UUID getUUID(EventBookingId id){
        return id == null ? null : id.id();
    }

    default EventBookingId getId(UUID id){
        return id == null ? null : new EventBookingId(id);
    }
}
