package at.fhv.eventmangement.domain.model;

import org.jilt.Builder;

public class ContactInfo {
    private String name;
    private String address;
    private String email;

    @Builder
    public ContactInfo(String name, String address, String email) {
        this.name = name;
        this.address = address;
        this.email = email;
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
}