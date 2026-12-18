package at.fhv.eventmangement.domain.exceptions;

public record ValidationError(String field, String message) {}