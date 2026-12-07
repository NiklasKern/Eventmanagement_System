package at.fhv.eventmangement.infrastructure.entities;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

@Entity
@Getter
@Setter
@NoArgsConstructor
@SuperBuilder
@Table(name = "organizer")
public class EventOrganizerEntity extends BaseEntity{
    @Embedded
    private ContactInfoEmbeddable contactInfo;
}