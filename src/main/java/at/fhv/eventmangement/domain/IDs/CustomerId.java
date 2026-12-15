package at.fhv.eventmangement.domain.IDs;

import java.util.Objects;
import java.util.UUID;

public record CustomerId(
        UUID id
) {
    public CustomerId {
        Objects.requireNonNull(id, "id can not be null");
    }
}
