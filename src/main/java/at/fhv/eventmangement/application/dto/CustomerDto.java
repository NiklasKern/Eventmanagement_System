package at.fhv.eventmangement.application.dto;

import at.fhv.eventmangement.domain.IDs.CustomerId;
import at.fhv.eventmangement.domain.model.CustomerType;

public record CustomerDto(
        CustomerId id,
        ContactInfoDto contactInfo,
        String phone,
        CustomerType customerType
) {
}
