package at.fhv.eventmangement.domain.model;

public class ContactInfo {
    private String name;
    private String address;
    private String email;

    public static ContactInfo create(){
        return new ContactInfo();
    }

    public ContactInfo(String name, String address, String email) {
        this.name = name;
        this.address = address;
        this.email = email;
    }

    public ContactInfo() {
    }

    public String getName() {
        return name;
    }

    public ContactInfo setName(String name) {
        this.name = name;
        return this;
    }

    public String getAddress() {
        return address;
    }

    public ContactInfo setAddress(String address) {
        this.address = address;
        return this;
    }

    public String getEmail() {
        return email;
    }

    public ContactInfo setEmail(String email) {
        this.email = email;
        return this;
    }
}