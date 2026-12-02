package at.fhv.eventmangement.domain.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.experimental.SuperBuilder;
import at.fhv.eventmangement.domain.exceptions.NotEventOwnerException;
import at.fhv.eventmangement.domain.exceptions.CustomerNotFoundException;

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
}