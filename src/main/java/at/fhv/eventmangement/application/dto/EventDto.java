package at.fhv.eventmangement.application.dto;

import at.fhv.eventmangement.domain.IDs.EventId;

import java.math.BigDecimal;
import java.util.List;

public record EventDto(
        EventId id,
        String name,
        String description,
        String location,
        BigDecimal price,
        Integer minParticipants,
        Integer maxParticipants,
        String eventStatus,
        EventCategoryDto eventCategory,
        EventOrganizerDto eventOrganizer,
        List<EventDateDto> eventDates
) {
}
