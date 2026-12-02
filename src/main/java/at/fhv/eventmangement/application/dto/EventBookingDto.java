package at.fhv.eventmangement.application.dto;

import at.fhv.eventmangement.domain.IDs.EventBookingId;
import at.fhv.eventmangement.domain.model.EventBookingStatus;
import at.fhv.eventmangement.domain.model.EventBookingType;
import at.fhv.eventmangement.domain.model.PaymentMethod;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public record EventBookingDto(
        EventBookingId id,
        String bookingNumber,
        CustomerDto customer,
        EventDateDto eventDate,
        EventBookingType eventBookingType,
        Integer places,
        BigDecimal price,
        PaymentMethod paymentMethod,
        LocalDate optionDate,
        LocalDate cancellationDate,
        EventBookingStatus eventBookingStatus,
        List<EventParticipantDto> eventParticipants,
        LocalDateTime created
) {
}
