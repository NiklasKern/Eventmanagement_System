package at.fhv.eventmangement.domain.model;

import at.fhv.eventmangement.domain.IDs.RoleId;
import at.fhv.eventmangement.domain.exceptions.DomainValidationException;
import at.fhv.eventmangement.domain.exceptions.ProtectedRoleException;
import at.fhv.eventmangement.domain.exceptions.RoleInUseException;
import at.fhv.eventmangement.domain.exceptions.ValidationError;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

public class Role {
    private RoleId id;
    private LocalDateTime created;
    private LocalDateTime updated;

    // Role names
    public static final String ADMIN = "Admin";
    public static final String CUSTOMER = "Customer";
    public static final String EVENT_PROVIDER = "Event Provider";
    public static final String EVENT_MANAGEMENT = "Event Management";
    public static final String CUSTOMER_MANAGEMENT = "Customer Management";
    public static final String FINANCE_DEPARTMENT = "Finance Department";
    public static final String ON_PREM_CUSTOMER_MANAGEMENT = "On Prem Customer Management";

    // without this nobody can modify permissions
    private static final EnumSet<Permissions> ADMIN_MUST_KEEP = EnumSet.of(Permissions.MANAGE_ROLES, Permissions.MANAGE_USERS);

    private String name;
    private String description;

    private Set<Permissions> permissions = EnumSet.noneOf(Permissions.class);

    // check if the role is builtIn, true for roles created by SecuritySetupServiceImpl
    // They cannot be renamed or deleted. Their permissions can be changed in the role manager,
    // so the DB decides what permissions they have in the end.
    private boolean builtIn;

    public boolean hasPermission(Permissions permission) {
        return permissions.contains(permission);
    }

    public Set<Permissions> getPermissions() {
        return Collections.unmodifiableSet(permissions);
    }

    public boolean isAdmin() {
        return ADMIN.equals(name);
    }



    //Ensures no user accounts are currently assigned to this role before deleting it
    public void ensureNotInUse(long assignedAccountCount) throws RoleInUseException {
        if (assignedAccountCount > 0) {
            throw new RoleInUseException();
        }
    }

    private static Set<Permissions> toEnumSet(Set<Permissions> permissions) {
        return permissions == null || permissions.isEmpty()
                ? EnumSet.noneOf(Permissions.class)
                : EnumSet.copyOf(permissions);
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
    //Replaces the role's permissions while ensuring the Admin role keeps its mandatory permissions
    public void changePermissions(Set<Permissions> newPermissions) throws ProtectedRoleException {
        Set<Permissions> normalized = toEnumSet(newPermissions);
        if (isAdmin() && !normalized.containsAll(ADMIN_MUST_KEEP)) {
            throw new ProtectedRoleException("the Admin role must keep the permissions to manage roles and users");
        }
        permissions = normalized;
    }

    public void changeDetails(String newName, String newDescription) throws ProtectedRoleException {
        String trimmedName = newName != null ? newName.trim() : null;
        if (builtIn && !name.equals(trimmedName)) {
            throw new ProtectedRoleException("built-in roles cannot be changed");
        }
        name = trimmedName;
        description = blankToNull(newDescription);
    }

    //Ensures this role is not a built-in role before deleting it
    public void ensureDeletable() throws ProtectedRoleException {
        if (this.builtIn) {
            throw new ProtectedRoleException("built-in roles cant be deleted");
        }
    }

    //Creates a new custom (non-built-in) role with normalized details and permissions
    public static Role createCustom(String name, String description, Set<Permissions> permissions) {
        return Role.builder()
                .setName(name != null ? name.trim() : null)
                .setDescription(blankToNull(description))
                .setPermissions(toEnumSet(permissions))
                .setBuiltIn(false)
                .build();
    }
    /**
     * Checks whether this role already has the given name (case-insensitive).
     */
    public boolean hasName(String otherName) {
        return this.name != null && this.name.equalsIgnoreCase(otherName);
    }

    /**
     * Creates a new built-in role with its initial default permissions.
     */
    public static Role createBuiltIn(String name, Set<Permissions> permissions) {
        return Role.builder()
                .setName(name != null ? name.trim() : null)
                .setDescription("Built-in role")
                .setPermissions(toEnumSet(permissions))
                .setBuiltIn(true)
                .build();
    }

    public Role(Builder b) {
        this.id = b.id;
        this.created = b.created;
        this.updated = b.updated;
        this.name = b.name;
        this.description = b.description;
        this.permissions = b.permissions != null ? b.permissions : EnumSet.noneOf(Permissions.class);
        this.builtIn = b.builtIn;
    }

    public static Builder builder(){
        return new Builder();
    }

    public RoleId getId() {
        return id;
    }

    public LocalDateTime getCreated() {
        return created;
    }

    public LocalDateTime getUpdated() {
        return updated;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public boolean isBuiltIn() {
        return builtIn;
    }

    public static final class Builder
    {
        private RoleId id;
        private LocalDateTime created;
        private LocalDateTime updated;
        private String name;
        private String description;
        private Set<Permissions> permissions;
        private boolean builtIn;

        public Builder setId(RoleId id) {
            this.id = id;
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

        public Builder setName(String name) {
            this.name = name;
            return this;
        }

        public Builder setDescription(String description) {
            this.description = description;
            return this;
        }

        public Builder setPermissions(Set<Permissions> permissions) {
            this.permissions = permissions;
            return this;
        }

        public Builder setBuiltIn(boolean builtIn) {
            this.builtIn = builtIn;
            return this;
        }

        public Role build()
        {
            List<ValidationError> errors = new ArrayList<>();

            if(name == null || name.isBlank())
            {
                errors.add(new ValidationError("name","must not be empty"));
            }

            if(name != null && name.length() > 50)
            {
                errors.add(new ValidationError("name","role name can not be longer than 50 characters"));
            }

            if(description != null && description.length() > 255)
            {
                errors.add(new ValidationError("description","description can not be longer than 255 characters"));
            }

            if (!errors.isEmpty()) {
                throw new DomainValidationException("Role", errors);
            }

            return new Role(this);
        }
    }
}
