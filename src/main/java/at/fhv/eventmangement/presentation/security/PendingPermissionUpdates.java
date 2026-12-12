package at.fhv.eventmangement.presentation.security;

import at.fhv.eventmangement.application.services.impl.SessionPermissionUpdater;
import at.fhv.eventmangement.domain.model.Permissions;
import org.springframework.context.event.EventListener;
import org.springframework.security.core.session.SessionDestroyedEvent;
import org.springframework.security.core.session.SessionInformation;
import org.springframework.security.core.session.SessionRegistry;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

// Remembers new permissions until that session sends its next request
public class PendingPermissionUpdates implements SessionPermissionUpdater {

    private final SessionRegistry sessionRegistry;

    private final Map<String, Set<String>> pending = new ConcurrentHashMap<>();

    public PendingPermissionUpdates(SessionRegistry sessionRegistry) {
        this.sessionRegistry = sessionRegistry;
    }

    @Override
    public void updatePermissions(String username, Set<Permissions> permissions) {
        Set<String> permissionNames = permissions.stream().map(Enum::name).collect(Collectors.toSet());

        for (Object principal : sessionRegistry.getAllPrincipals()) {
            if (principal instanceof UserDetails user && user.getUsername().equalsIgnoreCase(username)) {
                for (SessionInformation session : sessionRegistry.getAllSessions(principal, false)) {
                    pending.put(session.getSessionId(), permissionNames);
                }
            }
        }
    }

    // Returns the new permissions for this session and removes them from the list
    public Set<String> takeFor(String sessionId) {
        return pending.remove(sessionId);
    }

    // Session ended before the update was used
    @EventListener
    public void onSessionEnd(SessionDestroyedEvent event) {
        pending.remove(event.getId());
    }
}