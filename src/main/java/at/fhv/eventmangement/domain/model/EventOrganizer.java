package at.fhv.eventmangement.domain.model;

import lombok.*;
import lombok.experimental.SuperBuilder;

@Getter
@SuperBuilder
@AllArgsConstructor
public class EventOrganizer extends BaseModel{
    private ContactInfo contactInfo;
    // Creates a new event organizer with trimmed contact information.

    public static EventOrganizer create(String name, String address, String email) {
        return EventOrganizer.builder()
                .contactInfo(ContactInfo.builder()
                        .name(name != null ? name.trim() : null)
                        .address(address != null ? address.trim() : null)
                        .email(email != null ? email.trim() : null)
                        .build())
                .build();
    }
}