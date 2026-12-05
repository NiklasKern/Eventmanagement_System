package at.fhv.eventmangement.domain.model;

import at.fhv.eventmangement.domain.IDs.CustomerId;
import at.fhv.eventmangement.domain.IDs.EventOrganizerId;
import at.fhv.eventmangement.domain.IDs.UserAccountId;
import at.fhv.eventmangement.domain.exceptions.NotEventOwnerException;
import at.fhv.eventmangement.domain.exceptions.CustomerNotFoundException;
import at.fhv.eventmangement.domain.exceptions.ProtectedRoleException;
import at.fhv.eventmangement.domain.exceptions.EventOrganizerNotFoundException;

import java.time.LocalDateTime;
import java.util.Locale;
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

    // Normalizes a username by trimming whitespace and converting it to lowercase.

    public static String normalizeUsername(String username) {
        return username.trim().toLowerCase(Locale.ROOT);
    }

    //Creates a new enabled user account with a normalized username.

    public static UserAccount create(
            String username,
            String passwordHash,
            Role role,
            Customer customer,
            EventOrganizer organizer) {
        return UserAccount.create()
                .setUsername(normalizeUsername(username))
                .setPasswordHash(passwordHash)
                .setEnabled(true)
                .setRole(role)
                .setCustomer(customer)
                .setOrganizer(organizer);
    }

    //Checks whether this account is currently enabled and holds the admin role.

    public boolean isEnabledAdmin() {
        return this.enabled && this.role != null && this.role.isAdmin();
    }

    // Ensures this account is not the last remaining enabled admin before disabling or demoting it.

    public void ensureNotLastAdmin(long enabledAdminCount) throws ProtectedRoleException {
        if (isEnabledAdmin() && enabledAdminCount <= 1) {
            throw new ProtectedRoleException("Last admin can not be disabled or given another role");
        }
    }

    // Checks whether this account is already linked to the given customer ID.

    public boolean isLinkedToCustomer(CustomerId customerId) {
        return this.customer != null && customerId != null && customerId.equals(this.customer.getId());
    }

    //Checks whether this account is already linked to the given event organizer ID.

    public boolean isLinkedToOrganizer(EventOrganizerId organizerId) {
        return this.organizer != null && organizerId != null && organizerId.equals(this.organizer.getId());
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

    //Ensures this account is allowed to edit the given event.

    public void ensureCanEdit(Event event) throws NotEventOwnerException {
        if (!canEdit(event)) {
            throw new NotEventOwnerException();
        }
    }

    // Checks whether this account can create events (either linked to an organizer or permitted to edit all events).

    public boolean canCreateEvents() {
        return this.organizer != null || hasPermission(Permissions.EDIT_ALL_EVENTS);
    }

    // Returns the customer linked to this account, or throws if no customer is linked.

    public Customer requireCustomer() throws CustomerNotFoundException {
        if (this.customer == null) {
            throw new CustomerNotFoundException("Your account is not linked to a customer");
        }
        return this.customer;
    }

    public void enable() {
        this.enabled = true;
    }

    public void disable() {
        this.enabled = false;
    }

    private static final String NOT_LINKED_TO_ORGANIZER_MESSAGE =
            "Your account is not linked to an event organizer yet. Please contact an administrator.";

    // Checks whether this account may view and edit events across all organizers.

    public boolean canEditAllEvents() {
        return hasPermission(Permissions.EDIT_ALL_EVENTS);
    }

    // Resolves which organizer applies when this account creates a new event.
     //Accounts with EDIT_ALL_EVENTS may choose any organizer; others always use their linked organizer.

    public EventOrganizer resolveOrganizerForEvent(EventOrganizer chosenOrganizer)
            throws EventOrganizerNotFoundException {
        boolean mayChoose = canEditAllEvents();

        if (chosenOrganizer != null && mayChoose) {
            return chosenOrganizer;
        }
        if (this.organizer != null) {
            return this.organizer;
        }
        if (mayChoose) {
            throw new EventOrganizerNotFoundException("Please choose an organizer");
        }
        throw new EventOrganizerNotFoundException(NOT_LINKED_TO_ORGANIZER_MESSAGE);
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