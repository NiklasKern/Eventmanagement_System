package at.fhv.eventmangement.domain.IDs;

import java.util.Objects;
import java.util.UUID;

public record UserAccountId(
        UUID id
) {
    public UserAccountId {
        Objects.requireNonNull(id, "id can not be null");
    }
}