package cucumber.application.services;

import at.fhv.eventmangement.application.form.UserAccountForm;
import at.fhv.eventmangement.application.services.impl.UserAccountService;
import at.fhv.eventmangement.application.services.impl.SecuritySetupServiceImpl;
import at.fhv.eventmangement.domain.model.Permissions;
import at.fhv.eventmangement.domain.model.Role;
import at.fhv.eventmangement.domain.repositories.RoleRepository;
import at.fhv.eventmangement.domain.repositories.UserAccountRepository;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.mockito.ArgumentCaptor;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

public class SecuritySetupServiceTest {

    private final RoleRepository roleRepository = mock(RoleRepository.class);
    private final UserAccountRepository userAccountRepository = mock(UserAccountRepository.class);
    private final UserAccountService userAccountService = mock(UserAccountService.class);

    private final SecuritySetupServiceImpl service =
            new SecuritySetupServiceImpl(roleRepository, userAccountRepository, userAccountService);

    private final Role adminRole = Role.builder().id(UUID.randomUUID()).name(Role.ADMIN).build();
    private Exception error;

    // Given: roles

    @Given("no built-in role exists yet")
    public void noBuiltInRoleExists() {
        when(roleRepository.existsByNameIgnoreCase(any())).thenReturn(false);
    }

    @Given("all built-in roles already exist")
    public void allBuiltInRolesExist() {
        when(roleRepository.existsByNameIgnoreCase(any())).thenReturn(true);
    }

    @Given("the administrator role is stored")
    public void administratorRoleStored() {
        when(roleRepository.findByName(Role.ADMIN)).thenReturn(Optional.of(adminRole));
    }

    // Given: admin accounts

    @Given("an enabled administrator account exists")
    public void enabledAdministratorExists() {
        when(userAccountRepository.countEnabledByRoleId(adminRole.getId())).thenReturn(1L);
    }

    @Given("no enabled administrator account exists")
    public void noEnabledAdministratorExists() {
        when(userAccountRepository.countEnabledByRoleId(adminRole.getId())).thenReturn(0L);
    }

    // When

    @When("the built-in roles are set up")
    public void builtInRolesSetUp() {
        run(service::ensureBuiltInRoles);
    }

    @When("the admin account is set up for {string} with the password {string}")
    public void adminAccountSetUp(String username, String password) {
        run(() -> service.ensureAdminAccount(username, password));
    }

    // Then: roles

    @Then("exactly the seven built-in roles are created")
    public void sevenBuiltInRolesCreated() {
        assertNoError();
        assertThat(createdRoles()).extracting(Role::getName).containsExactlyInAnyOrder(
                Role.ADMIN, Role.CUSTOMER, Role.EVENT_PROVIDER, Role.EVENT_MANAGEMENT,
                Role.CUSTOMER_MANAGEMENT, Role.ON_PREM_CUSTOMER_MANAGEMENT, Role.FINANCE_DEPARTMENT);
    }

    @Then("all created roles are marked as built in")
    public void createdRolesAreBuiltIn() {
        assertNoError();
        assertThat(createdRoles()).allMatch(Role::isBuiltIn);
    }

    @Then("the administrator role is created with every permission")
    public void administratorCreatedWithEveryPermission() {
        assertNoError();
        assertThat(createdRoles()).filteredOn(Role::isAdmin).singleElement()
                .satisfies(admin -> assertThat(admin.getPermissions())
                        .containsExactlyInAnyOrder(Permissions.values()));
    }

    @Then("no role is created")
    public void noRoleCreated() {
        assertNoError();
        verify(roleRepository, never()).save(any());
    }

    // Then: accounts

    @Then("an account is created with the user name {string}, the password {string} and the administrator role")
    public void accountCreated(String username, String password) throws Exception {
        assertNoError();
        ArgumentCaptor<UserAccountForm> captor = ArgumentCaptor.forClass(UserAccountForm.class);
        verify(userAccountService).createAccount(captor.capture());
        assertThat(captor.getValue().getUsername()).isEqualTo(username);
        assertThat(captor.getValue().getPassword()).isEqualTo(password);
        assertThat(captor.getValue().getRoleId()).isEqualTo(adminRole.getId());
    }

    @Then("no account is created")
    public void noAccountCreated() {
        verifyNoInteractions(userAccountService);
    }

    @Then("the setup fails with {string} and a message containing {string}")
    public void setupFails(String exceptionName, String text) {
        assertThat(error).as("the setup should have failed").isNotNull();
        assertThat(error.getClass().getSimpleName()).isEqualTo(exceptionName);
        assertThat(error).hasMessageContaining(text);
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
        assertThat(error).as("the setup should have succeeded").isNull();
    }

    private List<Role> createdRoles() {
        ArgumentCaptor<Role> captor = ArgumentCaptor.forClass(Role.class);
        verify(roleRepository, times(7)).save(captor.capture());
        return captor.getAllValues();
    }
}