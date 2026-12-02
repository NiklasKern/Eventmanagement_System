package at.fhv.eventmangement.domain.model;

import at.fhv.eventmangement.domain.IDs.UserAccountId;

import java.time.LocalDateTime;
import java.util.Objects;

public class UserAccount {
    private UserAccountId id;
    private String username;
    private String passwordHash;
    private boolean enabled; //lets admin block an account
    private Role role;

    private Customer customer;
    private EventOrganizer organizer;

    private LocalDateTime created;
    private LocalDateTime updated;

    public static UserAccount create(){
        return new UserAccount();
    }

    public UserAccount(){
    }

    public UserAccount(UserAccountId id, String username, String passwordHash, boolean enabled, Role role, Customer customer, EventOrganizer organizer, LocalDateTime created, LocalDateTime updated) {
        this.id = id;
        this.username = username;
        this.passwordHash = passwordHash;
        this.enabled = enabled;
        this.role = role;
        this.customer = customer;
        this.organizer = organizer;
        this.created = created;
        this.updated = updated;
    }

    public boolean hasPermission(Permissions permissions) {
        return enabled && role != null && role.hasPermission(permissions);
    }

    public void changeRole(Role newRole) {
        this.role = Objects.requireNonNull(newRole, "Role must not be null");
    }

    public void changeLinks(Customer newCustomer, EventOrganizer newOrganizer) {
        this.customer = newCustomer;
        this.organizer = newOrganizer;
    }

    public void changePasswordHash(String newPasswordHash) {
        this.passwordHash = Objects.requireNonNull(newPasswordHash, "Password can not be null");
    }

    public boolean canEdit(Event event) {
        if (hasPermission(Permissions.EDIT_ALL_EVENTS)) {
            return true;
        }
        return hasPermission(Permissions.EDIT_OWN_EVENTS)
                && organizer != null
                && event.getEventOrganizer() != null
                && organizer.getId().equals(event.getEventOrganizer().getId());
    }

    public void enable() {
        this.enabled = true;
    }

    public void disable() {
        this.enabled = false;
    }

    public UserAccountId getId() {
        return id;
    }

    public UserAccount setId(UserAccountId id) {
        this.id = id;
        return this;
    }

    public String getUsername() {
        return username;
    }

    public UserAccount setUsername(String username) {
        this.username = username;
        return this;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public UserAccount setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
        return this;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public UserAccount setEnabled(boolean enabled) {
        this.enabled = enabled;
        return this;
    }

    public Role getRole() {
        return role;
    }

    public UserAccount setRole(Role role) {
        this.role = role;
        return this;
    }

    public Customer getCustomer() {
        return customer;
    }

    public UserAccount setCustomer(Customer customer) {
        this.customer = customer;
        return this;
    }

    public EventOrganizer getOrganizer() {
        return organizer;
    }

    public UserAccount setOrganizer(EventOrganizer organizer) {
        this.organizer = organizer;
        return this;
    }

    public LocalDateTime getCreated() {
        return created;
    }

    public UserAccount setCreated(LocalDateTime created) {
        this.created = created;
        return this;
    }

    public LocalDateTime getUpdated() {
        return updated;
    }

    public UserAccount setUpdated(LocalDateTime updated) {
        this.updated = updated;
        return this;
    }
}