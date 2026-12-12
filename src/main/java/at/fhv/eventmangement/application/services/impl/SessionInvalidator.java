package at.fhv.eventmangement.application.services.impl;

// Ends active login session of a user
public interface SessionInvalidator {
    void invalidateSessionsOf(String username);
}