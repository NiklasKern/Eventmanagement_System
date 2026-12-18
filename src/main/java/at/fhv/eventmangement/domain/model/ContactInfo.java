package at.fhv.eventmangement.domain.model;

import at.fhv.eventmangement.domain.exceptions.DomainValidationException;
import at.fhv.eventmangement.domain.exceptions.ValidationError;

import java.util.ArrayList;
import java.util.List;

public class ContactInfo {
    private String name;
    private String address;
    private String email;

    public ContactInfo(Builder b) {
        this.name = b.name;
        this.address = b.address;
        this.email = b.email;
    }

    public static Builder builder(){
        return new Builder();
    }

    public String getName() {
        return name;
    }

    public String getAddress() {
        return address;
    }

    public String getEmail() {
        return email;
    }

    public static final class Builder
    {
        private String name;
        private String address;
        private String email;

        public Builder setName(String name) {
            this.name = name;
            return this;
        }

        public Builder setAddress(String address) {
            this.address = address;
            return this;
        }

        public Builder setEmail(String email) {
            this.email = email;
            return this;
        }

        public ContactInfo build()
        {
            List<ValidationError> errors = new ArrayList<>();

            if(name == null || name.isBlank())
            {
                errors.add(new ValidationError("name","must not be empty"));
            }

            if(address == null || address.isBlank())
            {
                errors.add(new ValidationError("address","must not be empty"));
            }

            if(email == null || email.isBlank())
            {
                errors.add(new ValidationError("email","must not be empty"));
            }

            if (!errors.isEmpty()) {
                throw new DomainValidationException("ContactInfo", errors);
            }

            return new ContactInfo(this);
        }
    }
}
