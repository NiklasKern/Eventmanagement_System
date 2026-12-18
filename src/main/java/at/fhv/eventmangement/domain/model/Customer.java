package at.fhv.eventmangement.domain.model;

import at.fhv.eventmangement.domain.IDs.CustomerId;
import at.fhv.eventmangement.domain.exceptions.DomainValidationException;
import at.fhv.eventmangement.domain.exceptions.ValidationError;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Customer {
    private CustomerId id;
    private ContactInfo contactInfo;
    private String phone;
    private CustomerType customerType;

    private LocalDateTime created;
    private LocalDateTime updated;

    public Customer(Builder b) {
        this.id = b.id;
        this.contactInfo = b.contactInfo;
        this.phone = b.phone;
        this.customerType = b.customerType;
        this.created = b.created;
        this.updated = b.updated;
    }

    public static Builder builder(){
        return new Builder();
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

    public static final class Builder
    {
        private CustomerId id;
        private ContactInfo contactInfo;
        private String phone;
        private CustomerType customerType;
        private LocalDateTime created;
        private LocalDateTime updated;

        public Builder setId(CustomerId id) {
            this.id = id;
            return this;
        }

        public Builder setContactInfo(ContactInfo contactInfo) {
            this.contactInfo = contactInfo;
            return this;
        }

        public Builder setPhone(String phone) {
            this.phone = phone;
            return this;
        }

        public Builder setCustomerType(CustomerType customerType) {
            this.customerType = customerType;
            return this;
        }

        public Builder setCreated(LocalDateTime created) {
            this.created = created;
            return this;
        }

        public Builder setUpdated(LocalDateTime updated) {
            this.updated = updated;
            return this;
        }

        public Customer build()
        {
            List<ValidationError> errors = new ArrayList<>();

            if(contactInfo == null)
            {
                errors.add(new ValidationError("contactInfo","must not be null"));
            }

            if(customerType == null)
            {
                errors.add(new ValidationError("customerType","must not be null"));
            }

            if (!errors.isEmpty()) {
                throw new DomainValidationException("Customer", errors);
            }

            return new Customer(this);
        }
    }
}
