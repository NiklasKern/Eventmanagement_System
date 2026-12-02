package at.fhv.eventmangement.domain.model;

import java.util.UUID;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.time.LocalDateTime;

@Getter
@Setter
@SuperBuilder
@AllArgsConstructor
public class EventDate extends BaseModel {
    private Event event;
    private LocalDateTime startTime;
    private LocalDateTime endTime;

    /**
     * Checks whether this event date belongs to the given event ID
     */
    public boolean belongsTo(UUID eventId) {
        return this.event != null && eventId != null && eventId.equals(this.event.getId());
    }
    /**
     * Checks whether this event date starts after the given reference time
     */
    public boolean startsAfter(LocalDateTime referenceTime) {
        return this.startTime != null && this.startTime.isAfter(referenceTime);
    }
}