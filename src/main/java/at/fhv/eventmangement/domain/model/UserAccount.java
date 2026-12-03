package at.fhv.eventmangement.domain.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.experimental.SuperBuilder;
import at.fhv.eventmangement.domain.exceptions.NotEventOwnerException;
import at.fhv.eventmangement.domain.exceptions.CustomerNotFoundException;
import at.fhv.eventmangement.domain.exceptions.ProtectedRoleException;
import at.fhv.eventmangement.domain.exceptions.EventOrganizerNotFoundException;

import java.util.Locale;
import java.util.UUID;

import java.util.Objects;

@Getter
@SuperBuilder
@AllArgsConstructor
public class UserAccount extends BaseModel {
    private String username;
    private String passwordHash;
    private boolean enabled; //lets admin block an account
    private Role role;

    private Customer customer;
    private EventOrganizer organizer;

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
        return UserAccount.builder()
                .username(normalizeUsername(username))
                .passwordHash(passwordHash)
                .enabled(true)
                .role(role)
                .customer(customer)
                .organizer(organizer)
                .build();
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

    public boolean isLinkedToCustomer(UUID customerId) {
        return this.customer != null && customerId != null && customerId.equals(this.customer.getId());
    }

    //Checks whether this account is already linked to the given event organizer ID.

    public boolean isLinkedToOrganizer(UUID organizerId) {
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
}