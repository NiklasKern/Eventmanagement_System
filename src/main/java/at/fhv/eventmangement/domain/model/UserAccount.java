package at.fhv.eventmangement.domain.model;

import at.fhv.eventmangement.domain.IDs.CustomerId;
import at.fhv.eventmangement.domain.IDs.EventOrganizerId;
import at.fhv.eventmangement.domain.IDs.RoleId;
import at.fhv.eventmangement.domain.IDs.UserAccountId;
import at.fhv.eventmangement.domain.exceptions.CustomerNotFoundException;
import at.fhv.eventmangement.domain.exceptions.DomainValidationException;
import at.fhv.eventmangement.domain.exceptions.EventOrganizerNotFoundException;
import at.fhv.eventmangement.domain.exceptions.NotEventOwnerException;
import at.fhv.eventmangement.domain.exceptions.ProtectedRoleException;
import at.fhv.eventmangement.domain.exceptions.ValidationError;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

public class UserAccount {
    private UserAccountId id;
    private String username;
    private String passwordHash;
    private boolean enabled; //lets admin block an account

    private RoleId roleId;
    private CustomerId customerId;
    private EventOrganizerId organizerId;

    private LocalDateTime created;
    private LocalDateTime updated;

    public UserAccount(Builder b) {
        this.id = b.id;
        this.username = b.username;
        this.passwordHash = b.passwordHash;
        this.enabled = b.enabled;
        this.roleId = b.roleId;
        this.customerId = b.customerId;
        this.organizerId = b.organizerId;
        this.created = b.created;
        this.updated = b.updated;
    }

    public static Builder builder(){
        return new Builder();
    }

    // Normalizes a username by trimming whitespace and converting it to lowercase.

    public static String normalizeUsername(String username) {
        return username.trim().toLowerCase(Locale.ROOT);
    }

    //Checks whether this account is currently enabled and holds the admin role.

    public boolean isEnabledAdmin(Role role) {
        return this.enabled && role != null && role.isAdmin();
    }

    // Ensures this account is not the last remaining enabled admin before disabling or demoting it.

    public void ensureNotLastAdmin(Role role, long enabledAdminCount) throws ProtectedRoleException {
        if (isEnabledAdmin(role) && enabledAdminCount <= 1) {
            throw new ProtectedRoleException("Last admin can not be disabled or given another role");
        }
    }

    // Checks whether this account is already linked to the given customer ID.

    public boolean isLinkedToCustomer(CustomerId customerId) {
        return customerId != null && customerId.equals(this.customerId);
    }

    //Checks whether this account is already linked to the given event organizer ID.

    public boolean isLinkedToOrganizer(EventOrganizerId organizerId) {
        return organizerId != null && organizerId.equals(this.organizerId);
    }

    public boolean hasPermission(Role role, Permissions permissions) {
        return enabled && role != null && role.hasPermission(permissions);
    }

    public void changeRole(RoleId newRoleId) {
        this.roleId = Objects.requireNonNull(newRoleId, "Role must not be null");
    }

    public void changeLinks(CustomerId newCustomerId, EventOrganizerId newOrganizerId) {
        this.customerId = newCustomerId;
        this.organizerId = newOrganizerId;
    }

    public void changePasswordHash(String newPasswordHash) {
        this.passwordHash = Objects.requireNonNull(newPasswordHash, "Password can not be null");
    }

    public boolean canEdit(Role role, Event event) {
        if (hasPermission(role, Permissions.EDIT_ALL_EVENTS)) {
            return true;
        }
        return hasPermission(role, Permissions.EDIT_OWN_EVENTS)
                && organizerId != null
                && organizerId.equals(event.getEventOrganizerId());
    }

    //Ensures this account is allowed to edit the given event.

    public void ensureCanEdit(Role role, Event event) throws NotEventOwnerException {
        if (!canEdit(role, event)) {
            throw new NotEventOwnerException();
        }
    }

    // Checks whether this account can create events (either linked to an organizer or permitted to edit all events).

    public boolean canCreateEvents(Role role) {
        return this.organizerId != null || hasPermission(role, Permissions.EDIT_ALL_EVENTS);
    }

    // Returns the ID of the customer linked to this account, or throws if no customer is linked.

    public CustomerId requireCustomerId() throws CustomerNotFoundException {
        if (this.customerId == null) {
            throw new CustomerNotFoundException("Your account is not linked to a customer");
        }
        return this.customerId;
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

    public boolean canEditAllEvents(Role role) {
        return hasPermission(role, Permissions.EDIT_ALL_EVENTS);
    }

    // Resolves which organizer applies when this account creates a new event.
     //Accounts with EDIT_ALL_EVENTS may choose any organizer; others always use their linked organizer.

    public EventOrganizerId resolveOrganizerIdForEvent(Role role, EventOrganizerId chosenOrganizerId)
            throws EventOrganizerNotFoundException {
        boolean mayChoose = canEditAllEvents(role);

        if (chosenOrganizerId != null && mayChoose) {
            return chosenOrganizerId;
        }
        if (this.organizerId != null) {
            return this.organizerId;
        }
        if (mayChoose) {
            throw new EventOrganizerNotFoundException("Please choose an organizer");
        }
        throw new EventOrganizerNotFoundException(NOT_LINKED_TO_ORGANIZER_MESSAGE);
    }

    public UserAccountId getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public RoleId getRoleId() {
        return roleId;
    }

    public CustomerId getCustomerId() {
        return customerId;
    }

    public EventOrganizerId getOrganizerId() {
        return organizerId;
    }

    public LocalDateTime getCreated() {
        return created;
    }

    public LocalDateTime getUpdated() {
        return updated;
    }

    public static final class Builder
    {
        private UserAccountId id;
        private String username;
        private String passwordHash;
        private boolean enabled;
        private RoleId roleId;
        private CustomerId customerId;
        private EventOrganizerId organizerId;
        private LocalDateTime created;
        private LocalDateTime updated;

        public Builder setId(UserAccountId id) {
            this.id = id;
            return this;
        }

        public Builder setUsername(String username) {
            this.username = username;
            return this;
        }

        public Builder setPasswordHash(String passwordHash) {
            this.passwordHash = passwordHash;
            return this;
        }

        public Builder setEnabled(boolean enabled) {
            this.enabled = enabled;
            return this;
        }

        public Builder setRoleId(RoleId roleId) {
            this.roleId = roleId;
            return this;
        }

        public Builder setCustomerId(CustomerId customerId) {
            this.customerId = customerId;
            return this;
        }

        public Builder setOrganizerId(EventOrganizerId organizerId) {
            this.organizerId = organizerId;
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

        public UserAccount build()
        {
            List<ValidationError> errors = new ArrayList<>();

            if(username == null || username.isBlank())
            {
                errors.add(new ValidationError("username","username can not be empty"));
            }
            else if(username.length() < 3 || username.length() > 25)
            {
                errors.add(new ValidationError("username","username has to be between 3 and 25 characters long"));
            }
            else if(!username.matches("^[A-Za-z0-9._-]*$"))
            {
                errors.add(new ValidationError("username","username may only contain letters, numbers, '.', '_' and '-'"));
            }

            if(passwordHash == null || passwordHash.isBlank())
            {
                errors.add(new ValidationError("passwordHash","must not be empty"));
            }

            if(roleId == null)
            {
                errors.add(new ValidationError("roleId","must not be null"));
            }

            if (!errors.isEmpty()) {
                throw new DomainValidationException("UserAccount", errors);
            }

            return new UserAccount(this);
        }
    }
}
