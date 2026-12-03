package at.fhv.eventmangement.domain.model;

import at.fhv.eventmangement.domain.exceptions.ProtectedRoleException;
import at.fhv.eventmangement.domain.exceptions.RoleInUseException;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.experimental.SuperBuilder;

import java.util.Collections;
import java.util.EnumSet;
import java.util.Set;

@Getter
@SuperBuilder
@AllArgsConstructor
public class Role extends BaseModel {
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

    @Builder.Default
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
                .name(name != null ? name.trim() : null)
                .description(blankToNull(description))
                .permissions(toEnumSet(permissions))
                .builtIn(false)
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
                .name(name != null ? name.trim() : null)
                .description("Built-in role")
                .permissions(toEnumSet(permissions))
                .builtIn(true)
                .build();
    }




}