package at.fhv.eventmangement.domain.IDs;

import java.util.Objects;
import java.util.UUID;

public record EventOrganizerId(
        UUID id
) {
    public EventOrganizerId {
        Objects.requireNonNull(id, "id can not be null");
    }
}