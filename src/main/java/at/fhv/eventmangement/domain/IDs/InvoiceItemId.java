package at.fhv.eventmangement.domain.IDs;

import java.util.Objects;
import java.util.UUID;

public record InvoiceItemId(
        UUID id
) {
    public InvoiceItemId {
        Objects.requireNonNull(id, "id can not be null");
    }
}