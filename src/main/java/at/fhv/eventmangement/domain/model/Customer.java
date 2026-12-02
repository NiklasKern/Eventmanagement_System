package at.fhv.eventmangement.domain.model;

import lombok.*;
import lombok.experimental.SuperBuilder;

@Getter
@SuperBuilder
@AllArgsConstructor
public class Customer extends BaseModel {
    private ContactInfo contactInfo;
    private String phone;
    private CustomerType customerType;

    /**
     * Creates a new customer with trimmed contact information.
     */
    public static Customer create(
            String name,
            String address,
            String email,
            String phone,
            CustomerType customerType) {
        return Customer.builder()
                .contactInfo(ContactInfo.builder()
                        .name(name != null ? name.trim() : null)
                        .address(address != null ? address.trim() : null)
                        .email(email != null ? email.trim() : null)
                        .build())
                .phone(phone)
                .customerType(customerType)
                .build();
    }
}