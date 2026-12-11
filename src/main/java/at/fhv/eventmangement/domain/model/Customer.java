package at.fhv.eventmangement.domain.model;

import at.fhv.eventmangement.domain.IDs.CustomerId;

import java.time.LocalDateTime;
import org.jilt.Builder;

public class Customer {
    private CustomerId id;
    private ContactInfo contactInfo;
    private String phone;
    private CustomerType customerType;

    private LocalDateTime created;
    private LocalDateTime updated;

    @Builder
    public Customer(CustomerId id, ContactInfo contactInfo, String phone, CustomerType customerType, LocalDateTime created, LocalDateTime updated) {
        this.id = id;
        this.contactInfo = contactInfo;
        this.phone = phone;
        this.customerType = customerType;
        this.created = created;
        this.updated = updated;
    }

    public CustomerId getId() {
        return id;
    }

    public ContactInfo getContactInfo() {
        return contactInfo;
    }

    public String getPhone() {
        return phone;
    }

    public CustomerType getCustomerType() {
        return customerType;
    }

    public LocalDateTime getCreated() {
        return created;
    }

    public LocalDateTime getUpdated() {
        return updated;
    }
}