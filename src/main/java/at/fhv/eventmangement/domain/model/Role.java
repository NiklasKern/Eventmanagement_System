package at.fhv.eventmangement.domain.model;

import at.fhv.eventmangement.domain.IDs.RoleId;
import at.fhv.eventmangement.domain.exceptions.ProtectedRoleException;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.EnumSet;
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

    public void changePermissions(Set<Permissions> newPermissions) throws ProtectedRoleException {
        if (isAdmin() && !newPermissions.containsAll(ADMIN_MUST_KEEP)) {
            throw new ProtectedRoleException("the Admin role must keep the permissions to manage roles and users");
        }
        permissions = newPermissions.isEmpty()
                ? EnumSet.noneOf(Permissions.class)
                : EnumSet.copyOf(newPermissions);
    }

    public void changeDetails(String newName, String newDescription) throws ProtectedRoleException {
        if (builtIn && !name.equals(newName)) {
            throw new ProtectedRoleException("built-in roles cannot be changed");
        }
        name = newName;
        description = newDescription;
    }

    public static Role create(){
        return new Role();
    }

    public Role(){
    }

    public Role(RoleId id, LocalDateTime created, LocalDateTime updated, String name, String description, Set<Permissions> permissions, boolean builtIn) {
        this.id = id;
        this.created = created;
        this.updated = updated;
        this.name = name;
        this.description = description;
        this.permissions = permissions;
        this.builtIn = builtIn;
    }

    public RoleId getId() {
        return id;
    }

    public Role setId(RoleId id) {
        this.id = id;
        return this;
    }

    public LocalDateTime getCreated() {
        return created;
    }

    public Role setCreated(LocalDateTime created) {
        this.created = created;
        return this;
    }

    public LocalDateTime getUpdated() {
        return updated;
    }

    public Role setUpdated(LocalDateTime updated) {
        this.updated = updated;
        return this;
    }

    public String getName() {
        return name;
    }

    public Role setName(String name) {
        this.name = name;
        return this;
    }

    public String getDescription() {
        return description;
    }

    public Role setDescription(String description) {
        this.description = description;
        return this;
    }

    public Role setPermissions(Set<Permissions> permissions) {
        this.permissions = permissions;
        return this;
    }

    public boolean isBuiltIn() {
        return builtIn;
    }

    public Role setBuiltIn(boolean builtIn) {
        this.builtIn = builtIn;
        return this;
    }
}