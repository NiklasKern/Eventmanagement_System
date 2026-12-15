package at.fhv.eventmangement.domain.IDs;

import java.util.Objects;
import java.util.UUID;

public record EventCategoryId(
        UUID id
) {
    public EventCategoryId {
        Objects.requireNonNull(id, "id can not be null");
    }
}