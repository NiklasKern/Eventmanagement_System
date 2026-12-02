package at.fhv.eventmangement.domain.model;

import at.fhv.eventmangement.domain.exceptions.EventAlreadyCancelledException;
import at.fhv.eventmangement.domain.exceptions.EventNotBookableException;
import at.fhv.eventmangement.domain.exceptions.NotEnoughPlacesException;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@SuperBuilder
@AllArgsConstructor
public class Event extends BaseModel{
    private String name;
    private String description;
    private String location;
    private BigDecimal price;
    private int minParticipants;
    private int maxParticipants;
    private EventStatus eventStatus;
    private EventCategory eventCategory;
    private EventOrganizer eventOrganizer;
    @Builder.Default
    private List<EventDate> eventDates = new ArrayList<>();
    public void cancel() throws EventAlreadyCancelledException {
        if (this.eventStatus == EventStatus.CANCELLED) {
            throw new EventAlreadyCancelledException();
        }
        this.eventStatus = EventStatus.CANCELLED;
    }

    public boolean isCancelled() {
        return this.eventStatus == EventStatus.CANCELLED;
    }

    //Ensures the event is active and open for bookings//

    public void ensureBookable() throws EventNotBookableException {
        if (this.eventStatus != EventStatus.ACTIVE) {
            throw new EventNotBookableException();
        }
    }
    //Ensures enough capacity remains for the requested number of places//

    public void ensureEnoughPlaces(int alreadyBooked, int requestedPlaces) throws NotEnoughPlacesException {
        int remainingPlaces = this.maxParticipants - alreadyBooked;
        if (requestedPlaces > remainingPlaces) {
            throw new NotEnoughPlacesException(remainingPlaces);
        }
    }
    //Calculates the total price for the given number of places//
    public BigDecimal calculatePrice(int places) {
        return this.price.multiply(BigDecimal.valueOf(places));
    }
}