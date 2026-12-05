package at.fhv.eventmangement.domain.model;

import at.fhv.eventmangement.domain.IDs.CustomerId;

import java.time.LocalDateTime;

public class Customer {
    private CustomerId id;
    private ContactInfo contactInfo;
    private String phone;
    private CustomerType customerType;

    private LocalDateTime created;
    private LocalDateTime updated;

    public static Customer create() {
        return new Customer();
    }

    /**
     * Creates a new customer with trimmed contact information.
     */
    public static Customer create(
            String name,
            String address,
            String email,
            String phone,
            CustomerType customerType) {
        return Customer.create()
                .setContactInfo(ContactInfo.create()
                        .setName(name != null ? name.trim() : null)
                        .setAddress(address != null ? address.trim() : null)
                        .setEmail(email != null ? email.trim() : null))
                .setPhone(phone)
                .setCustomerType(customerType);
    }

    public Customer() {
    }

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

    public Customer setId(CustomerId id) {
        this.id = id;
        return this;
    }

    public ContactInfo getContactInfo() {
        return contactInfo;
    }

    public Customer setContactInfo(ContactInfo contactInfo) {
        this.contactInfo = contactInfo;
        return this;
    }

    public String getPhone() {
        return phone;
    }

    public Customer setPhone(String phone) {
        this.phone = phone;
        return this;
    }

    public CustomerType getCustomerType() {
        return customerType;
    }

    public Customer setCustomerType(CustomerType customerType) {
        this.customerType = customerType;
        return this;
    }

    public LocalDateTime getCreated() {
        return created;
    }

    public Customer setCreated(LocalDateTime created) {
        this.created = created;
        return this;
    }

    public LocalDateTime getUpdated() {
        return updated;
    }

    public Customer setUpdated(LocalDateTime updated) {
        this.updated = updated;
        return this;
    }
}