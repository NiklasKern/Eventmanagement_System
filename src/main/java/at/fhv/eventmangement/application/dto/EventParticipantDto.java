package at.fhv.eventmangement.application.dto;

import at.fhv.eventmangement.domain.IDs.EventParticipantId;

public record EventParticipantDto(
        EventParticipantId id,
        CustomerDto customer,
        String name,
        boolean checkedIn,
        boolean checkedOut
) {
}
