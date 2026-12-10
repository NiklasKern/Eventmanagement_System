package at.fhv.eventmangement.infrastructure.mappers;

import at.fhv.eventmangement.domain.IDs.EventBookingId;
import at.fhv.eventmangement.domain.model.EventBooking;
import at.fhv.eventmangement.infrastructure.entities.EventBookingEntity;
import org.mapstruct.AfterMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import java.util.UUID;

@Mapper(componentModel = "spring", uses = {CustomerEntityMapper.class, EventEntityMapper.class, EventParticipantEntityMapper.class})
public interface EventBookingEntityMapper {
    @Mapping(target = "customerId", source = "customer.id")
    @Mapping(target = "eventDateId", source = "eventDate.id")
    @Mapping(target = "eventId", source = "eventDate.event.id")
    EventBooking toDomain(EventBookingEntity entity);

    @Mapping(target = "customer", ignore = true)
    @Mapping(target = "eventDate", ignore = true)
    EventBookingEntity toEntity(EventBooking domain);

    //Participant needs the reference to its booking
    @AfterMapping
    default void linkParticipants(@MappingTarget EventBookingEntity booking) {
        if (booking.getEventParticipants() != null) {
            booking.getEventParticipants().forEach(p -> p.setEventBooking(booking));
        }
    }

    default UUID getUUID(EventBookingId id){
        return id == null ? null : id.id();
    }

    default EventBookingId getId(UUID id){
        return id == null ? null : new EventBookingId(id);
    }
}
