package at.fhv.eventmangement.application.dto;

import at.fhv.eventmangement.domain.IDs.EventCategoryId;

public record EventCategoryDto(
        EventCategoryId id,
        String categoryName
) {
}
