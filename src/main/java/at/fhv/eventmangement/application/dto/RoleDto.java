package at.fhv.eventmangement.application.dto;

import at.fhv.eventmangement.domain.IDs.RoleId;
import at.fhv.eventmangement.domain.model.Permissions;

import java.util.Set;

public record RoleDto(
        RoleId id,
        String name,
        String description,
        Set<Permissions> permissions,
        boolean builtIn
) {
}