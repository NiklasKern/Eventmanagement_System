package at.fhv.eventmangement.domain.IDs;

import java.util.Objects;
import java.util.UUID;

public record EventBookingId(
        UUID id
) {
    public EventBookingId {
        Objects.requireNonNull(id, "id can not be null");
    }
}