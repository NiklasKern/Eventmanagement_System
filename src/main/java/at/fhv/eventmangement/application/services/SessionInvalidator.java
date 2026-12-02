package at.fhv.eventmangement.application.services;

// Ends active login session of a user
public interface SessionInvalidator {
    void invalidateSessionsOf(String username);
}