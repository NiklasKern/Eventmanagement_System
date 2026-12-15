package at.fhv.eventmangement.domain.IDs;

import java.util.Objects;
import java.util.UUID;

public record RoleId(
        UUID id
) {
    public RoleId {
        Objects.requireNonNull(id, "id can not be null");
    }
}