package at.fhv.eventmangement.application.dto;

import at.fhv.eventmangement.domain.IDs.EventOrganizerId;

public record EventOrganizerDto(
        EventOrganizerId id,
        ContactInfoDto contactInfo
) {
}
