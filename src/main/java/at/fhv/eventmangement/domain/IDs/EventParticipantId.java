package at.fhv.eventmangement.domain.IDs;

import java.util.Objects;
import java.util.UUID;

public record EventParticipantId(
        UUID id
) {
    public EventParticipantId {
        Objects.requireNonNull(id, "id can not be null");
    }
}