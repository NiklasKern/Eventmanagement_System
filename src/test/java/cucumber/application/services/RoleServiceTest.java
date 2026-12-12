package cucumber.application.services;

import at.fhv.eventmangement.application.form.RoleForm;
import at.fhv.eventmangement.application.mappers.RoleMapper;
import at.fhv.eventmangement.application.services.impl.SessionPermissionUpdater;
import at.fhv.eventmangement.application.services.impl.RoleServiceImpl;
import at.fhv.eventmangement.domain.model.Permissions;
import at.fhv.eventmangement.domain.model.Role;
import at.fhv.eventmangement.domain.model.UserAccount;
import at.fhv.eventmangement.domain.repositories.RoleRepository;
import at.fhv.eventmangement.domain.repositories.UserAccountRepository;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.mockito.ArgumentCaptor;

import java.util.Arrays;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class RoleServiceTest {

    private final RoleRepository roleRepository = mock(RoleRepository.class);
    private final UserAccountRepository userAccountRepository = mock(UserAccountRepository.class);
    private final RoleMapper roleMapper = mock(RoleMapper.class);
    private final SessionPermissionUpdater sessionPermissionUpdater = mock(SessionPermissionUpdater.class);

    private final RoleServiceImpl service = new RoleServiceImpl(
            roleRepository, userAccountRepository, roleMapper, sessionPermissionUpdater);

    private final Map<String, Role> roles = new HashMap<>();
    private Exception error;

    {
        when(roleRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
    }

    // Given: roles

    @Given("a role named {string} already exists")
    public void roleNameTaken(String name) {
        when(roleRepository.existsByNameIgnoreCase(name)).thenReturn(true);
    }

    @Given("the built-in administrator role exists with all permissions")
    public void builtInAdministratorExists() {
        store(Role.builder().id(UUID.randomUUID()).name(Role.ADMIN).builtIn(true)
                .permissions(EnumSet.allOf(Permissions.class)).build());
    }

    @Given("the built-in customer role exists")
    public void builtInCustomerExists() {
        store(Role.builder().id(UUID.randomUUID()).name(Role.CUSTOMER).builtIn(true).build());
    }

    @Given("the role {string} exists with the permissions {string}")
    public void roleWithPermissions(String name, String permissionList) {
        store(Role.builder().id(UUID.randomUUID()).name(name).permissions(permissions(permissionList)).build());
    }

    @Given("the custom role {string} exists")
    public void customRoleExists(String name) {
        store(Role.builder().id(UUID.randomUUID()).name(name).build());
    }

    // Given: accounts with a role

    @Given("the accounts {string} and {string} have the role {string}")
    public void twoAccountsHaveRole(String first, String second, String roleName) {
        Role role = roles.get(roleName);
        when(userAccountRepository.findByRoleId(role.getId())).thenReturn(List.of(
                UserAccount.builder().id(UUID.randomUUID()).username(first).role(role).build(),
                UserAccount.builder().id(UUID.randomUUID()).username(second).role(role).build()));
    }

    @Given("{int} accounts have the role {string}")
    public void accountsHaveRole(int count, String roleName) {
        when(userAccountRepository.countByRoleId(roles.get(roleName).getId())).thenReturn((long) count);
    }

    @Given("no account has the role {string}")
    public void noAccountHasRole(String roleName) {
        when(userAccountRepository.countByRoleId(roles.get(roleName).getId())).thenReturn(0L);
    }

    // When

    @When("I create the role {string} described as {string} with the permissions {string}")
    public void iCreateTheRole(String name, String description, String permissionList) {
        run(() -> service.createRole(new RoleForm(name, description, permissions(permissionList))));
    }

    @When("I create the role {string} with no description and no permissions")
    public void iCreateTheRoleWithoutDetails(String name) {
        run(() -> service.createRole(new RoleForm(name, null, Set.of())));
    }

    @When("I update the administrator role, keeping its name, to the permissions {string}")
    public void iUpdateTheAdministratorRole(String permissionList) {
        UUID id = roles.get(Role.ADMIN).getId();
        run(() -> service.updateRole(id, new RoleForm(Role.ADMIN, null, permissions(permissionList))));
    }

    @When("I update the role {string} to the name {string}, the description {string} and the permissions {string}")
    public void iUpdateTheRole(String role, String name, String description, String permissionList) {
        UUID id = roles.get(role).getId();
        run(() -> service.updateRole(id, new RoleForm(name, description, permissions(permissionList))));
    }

    @When("I delete the customer role")
    public void iDeleteTheCustomerRole() {
        run(() -> service.deleteRole(roles.get(Role.CUSTOMER).getId()));
    }

    @When("I delete the role {string}")
    public void iDeleteTheRole(String name) {
        run(() -> service.deleteRole(roles.get(name).getId()));
    }

    // Then: creating

    @Then("the saved role is called {string}")
    public void savedRoleName(String name) {
        assertThat(savedRole().getName()).isEqualTo(name);
    }

    @Then("the saved role has exactly the permissions {string}")
    public void savedRolePermissions(String permissionList) {
        assertThat(savedRole().getPermissions()).containsExactlyInAnyOrderElementsOf(permissions(permissionList));
    }

    @Then("the saved role is not built in")
    public void savedRoleNotBuiltIn() {
        assertThat(savedRole().isBuiltIn()).isFalse();
    }

    // Then: rejections and saving

    @Then("the role request is rejected with {string}")
    public void rejectedWith(String exceptionName) {
        assertThat(error).as("the request should have been rejected").isNotNull();
        assertThat(error.getClass().getSimpleName()).isEqualTo(exceptionName);
    }

    @Then("the role is not saved")
    public void roleNotSaved() {
        verify(roleRepository, never()).save(any());
    }

    // Then: sessions

    @Then("the sessions of {string} and {string} get the permissions {string}")
    public void sessionsUpdated(String first, String second, String permissionList) {
        assertNoError();
        Set<Permissions> expected = permissions(permissionList);
        verify(sessionPermissionUpdater).updatePermissions(first, expected);
        verify(sessionPermissionUpdater).updatePermissions(second, expected);
    }

    @Then("no session permissions are changed")
    public void noSessionChanged() {
        assertNoError();
        verify(sessionPermissionUpdater, never()).updatePermissions(anyString(), any());
    }

    // Then: deleting

    @Then("no role is deleted")
    public void noRoleDeleted() {
        verify(roleRepository, never()).deleteById(any());
    }

    @Then("the role {string} is deleted")
    public void roleDeleted(String name) {
        assertNoError();
        verify(roleRepository).deleteById(roles.get(name).getId());
    }

    // Helpers

    private interface ThrowingAction {
        void run() throws Exception;
    }

    private void run(ThrowingAction action) {
        try {
            action.run();
        } catch (Exception e) {
            error = e;
        }
    }

    private void assertNoError() {
        assertThat(error).as("the action should have succeeded").isNull();
    }

    private void store(Role role) {
        roles.put(role.getName(), role);
        when(roleRepository.findById(role.getId())).thenReturn(Optional.of(role));
    }

    private Role savedRole() {
        assertNoError();
        ArgumentCaptor<Role> captor = ArgumentCaptor.forClass(Role.class);
        verify(roleRepository).save(captor.capture());
        return captor.getValue();
    }

    // "EVENT_VIEW, VIEW_ALL_BOOKINGS" becomes a set of permissions, "" an empty set
    private static EnumSet<Permissions> permissions(String list) {
        return list.isBlank()
                ? EnumSet.noneOf(Permissions.class)
                : Arrays.stream(list.split(","))
                .map(String::trim)
                .map(Permissions::valueOf)
                .collect(Collectors.toCollection(() -> EnumSet.noneOf(Permissions.class)));
    }
}