package at.fhv.eventmangement.application.dto;

import at.fhv.eventmangement.domain.IDs.EventDateId;

import java.time.LocalDateTime;

public record EventDateDto(
        EventDateId id,
        LocalDateTime startTime,
        LocalDateTime endTime
) {
}
