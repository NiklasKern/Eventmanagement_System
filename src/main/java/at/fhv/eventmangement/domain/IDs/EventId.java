package at.fhv.eventmangement.domain.IDs;

import java.util.Objects;
import java.util.UUID;

public record EventId(
        UUID id
) {
    public EventId {
        Objects.requireNonNull(id, "id can not be null");
    }
}