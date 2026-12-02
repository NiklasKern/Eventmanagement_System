package at.fhv.eventmangement.domain.model;

import lombok.*;
import lombok.experimental.SuperBuilder;

@Getter
@SuperBuilder
@AllArgsConstructor
public class EventCategory extends BaseModel {
    private String categoryName;
    //Creates a new event category with a trimmed name.

    public static EventCategory create(String categoryName) {
        return EventCategory.builder()
                .categoryName(categoryName != null ? categoryName.trim() : null)
                .build();
    }
}