package at.fhv.eventmangement.application.mappers;

import at.fhv.eventmangement.application.dto.EventBookingDto;
import at.fhv.eventmangement.application.dto.EventParticipantDto;
import at.fhv.eventmangement.domain.IDs.EventBookingId;
import at.fhv.eventmangement.domain.model.Customer;
import at.fhv.eventmangement.domain.model.EventBooking;
import at.fhv.eventmangement.domain.model.EventDate;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;
import java.util.UUID;

@Mapper(componentModel = "spring", uses = {CustomerMapper.class, EventDateMapper.class,EventParticipantMapper.class})
public interface EventBookingMapper {
    @Mapping(target = "customerId", source = "customer.id")
    @Mapping(target = "eventDateId", source = "eventDate.id")
    @Mapping(target = "eventId", ignore = true)
    @Mapping(target = "created", ignore = true)
    @Mapping(target = "updated", ignore = true)
    EventBooking fromDto(EventBookingDto eventBookingDto);
    @Mapping(target = "id", source = "eventBooking.id")
    @Mapping(target = "created", source = "eventBooking.created")
    @Mapping(target = "eventParticipants", source = "participantDtos")
    EventBookingDto toDto(EventBooking eventBooking, Customer customer, EventDate eventDate,
                          List<EventParticipantDto> participantDtos);

    default UUID getUUID(EventBookingId id){
        return id == null ? null : id.id();
    }

    default EventBookingId getId(UUID id){
        return id == null ? null : new EventBookingId(id);
    }
}
