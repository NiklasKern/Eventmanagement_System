package at.fhv.eventmangement.infrastructure.security;

import at.fhv.eventmangement.application.services.impl.SessionInvalidator;
import org.springframework.security.core.session.SessionInformation;
import org.springframework.security.core.session.SessionRegistry;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

@Component
public class SpringSessionInvalidator implements SessionInvalidator {
    private final SessionRegistry sessionRegistry;

    public SpringSessionInvalidator(SessionRegistry sessionRegistry) {
        this.sessionRegistry = sessionRegistry;
    }

    // When the user makes the next request they get logged out and sent to /login?expired
    @Override
    public void invalidateSessionsOf(String username) {
        for (Object principal : sessionRegistry.getAllPrincipals()) {
            if (principal instanceof UserDetails user && user.getUsername().equalsIgnoreCase(username)) {
                sessionRegistry.getAllSessions(principal, false).forEach(SessionInformation::expireNow);
            }
        }
    }
}