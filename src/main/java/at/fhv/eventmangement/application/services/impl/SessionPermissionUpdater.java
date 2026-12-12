package at.fhv.eventmangement.application.services.impl;

import at.fhv.eventmangement.domain.model.Permissions;

import java.util.Set;

// Gives logged-in users new permissions on their next request, without logging them out
public interface SessionPermissionUpdater {
    void updatePermissions(String username, Set<Permissions> permissions);
}