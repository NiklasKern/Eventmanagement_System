package at.fhv.eventmangement.application.dto;

import at.fhv.eventmangement.domain.IDs.CustomerId;
import at.fhv.eventmangement.domain.IDs.EventOrganizerId;
import at.fhv.eventmangement.domain.IDs.RoleId;
import at.fhv.eventmangement.domain.IDs.UserAccountId;

public record UserAccountDto(
        UserAccountId id,
        String username,
        boolean enabled,
        RoleId roleId,
        String roleName,
        CustomerId customerId,
        EventOrganizerId eventOrganizerId
) {
}
