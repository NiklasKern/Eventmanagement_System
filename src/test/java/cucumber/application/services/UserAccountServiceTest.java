package cucumber.application.services;

import at.fhv.eventmangement.application.form.PasswordChangeForm;
import at.fhv.eventmangement.application.form.UserAccountForm;
import at.fhv.eventmangement.application.mappers.UserAccountMapper;
import at.fhv.eventmangement.application.services.impl.PasswordHasher;
import at.fhv.eventmangement.application.services.impl.SessionInvalidator;
import at.fhv.eventmangement.application.services.impl.SessionPermissionUpdater;
import at.fhv.eventmangement.application.services.impl.UserAccountServiceImpl;
import at.fhv.eventmangement.domain.model.Customer;
import at.fhv.eventmangement.domain.model.EventOrganizer;
import at.fhv.eventmangement.domain.model.Permissions;
import at.fhv.eventmangement.domain.model.Role;
import at.fhv.eventmangement.domain.model.UserAccount;
import at.fhv.eventmangement.domain.repositories.CustomerRepository;
import at.fhv.eventmangement.domain.repositories.EventOrganizerRepository;
import at.fhv.eventmangement.domain.repositories.RoleRepository;
import at.fhv.eventmangement.domain.repositories.UserAccountRepository;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.mockito.ArgumentCaptor;

import java.util.Arrays;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class UserAccountServiceTest {

    private final UserAccountRepository userAccountRepository = mock(UserAccountRepository.class);
    private final RoleRepository roleRepository = mock(RoleRepository.class);
    private final CustomerRepository customerRepository = mock(CustomerRepository.class);
    private final EventOrganizerRepository eventOrganizerRepository = mock(EventOrganizerRepository.class);
    private final PasswordHasher passwordHasher = mock(PasswordHasher.class);
    private final UserAccountMapper userAccountMapper = mock(UserAccountMapper.class);
    private final SessionInvalidator sessionInvalidator = mock(SessionInvalidator.class);
    private final SessionPermissionUpdater sessionPermissionUpdater = mock(SessionPermissionUpdater.class);

    private final UserAccountServiceImpl service = new UserAccountServiceImpl(
            userAccountRepository, roleRepository, customerRepository, eventOrganizerRepository,
            passwordHasher, userAccountMapper, sessionInvalidator, sessionPermissionUpdater);

    private final Map<String, Role> roles = new HashMap<>();
    private final Map<String, UserAccount> accounts = new HashMap<>();
    private final Map<String, Customer> customers = new HashMap<>();
    private final Map<String, EventOrganizer> organizers = new HashMap<>();
    private Exception error;

    // Plumbing, not behaviour: saving returns the saved account itself
    {
        when(userAccountRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
    }

    // Given: roles, hashing and taken names

    @Given("a stored role of the kind {string}")
    public void storedRole(String kind) {
        role(kind);
    }

    @Given("a stored role of the kind {string} with the permissions {string}")
    public void storedRoleWithPermissions(String kind, String permissionList) {
        Role role = Role.builder().id(UUID.randomUUID()).name(roleName(kind))
                .permissions(permissions(permissionList)).build();
        roles.put(kind, role);
        when(roleRepository.findById(role.getId())).thenReturn(Optional.of(role));
    }

    @Given("the password hasher turns {string} into {string}")
    public void hasherTurns(String password, String hash) {
        when(passwordHasher.hash(password)).thenReturn(hash);
    }

    @Given("the user name {string} is already taken")
    public void userNameTaken(String username) {
        when(userAccountRepository.existsByUsernameIgnoreCase(username)).thenReturn(true);
    }

    // Given: customers and organizers

    @Given("a stored customer {string} that is already linked to an account")
    public void customerAlreadyLinked(String name) {
        when(userAccountRepository.existsByCustomerId(customer(name).getId())).thenReturn(true);
    }

    @Given("a stored customer {string} that is not linked to any account")
    public void customerNotLinked(String name) {
        when(userAccountRepository.existsByCustomerId(customer(name).getId())).thenReturn(false);
    }

    @Given("a stored organizer {string} that is already linked to an account")
    public void organizerAlreadyLinked(String name) {
        when(userAccountRepository.existsByOrganizerId(organizer(name).getId())).thenReturn(true);
    }

    // Given: accounts

    @Given("an enabled user account {string} with the role of the kind {string}")
    public void enabledAccount(String username, String kind) {
        UserAccount account = UserAccount.builder()
                .id(UUID.randomUUID()).username(username).enabled(true).role(role(kind)).build();
        accounts.put(username, account);
        when(userAccountRepository.findById(account.getId())).thenReturn(Optional.of(account));
    }

    @Given("the role of the kind {string} has {int} enabled user account(s)")
    public void enabledAccountsOfRole(String kind, int count) {
        when(userAccountRepository.countEnabledByRoleId(role(kind).getId())).thenReturn((long) count);
    }

    @Given("the user account {string} is already linked to the customer {string}")
    public void accountLinkedToCustomer(String username, String customerName) {
        UserAccount account = accounts.get(username);
        account.changeLinks(customer(customerName), account.getOrganizer());
    }

    @Given("the user account {string} is already linked to the organizer {string}")
    public void accountLinkedToOrganizer(String username, String organizerName) {
        UserAccount account = accounts.get(username);
        account.changeLinks(account.getCustomer(), organizer(organizerName));
    }

    // When: creating

    @When("I create a user account for {string} with the password {string} and the role of the kind {string}")
    public void createAccount(String username, String password, String kind) {
        run(() -> service.createAccount(form(username, password, role(kind).getId())));
    }

    @When("I create a user account for {string} with the password {string} and an unknown role")
    public void createAccountWithUnknownRole(String username, String password) {
        run(() -> service.createAccount(form(username, password, UUID.randomUUID())));
    }

    @When("I create a user account for {string} with the password {string}, the role of the kind {string} and the customer {string}")
    public void createAccountWithCustomer(String username, String password, String kind, String customerName) {
        UserAccountForm form = form(username, password, role(kind).getId());
        form.setCustomerId(customer(customerName).getId());
        run(() -> service.createAccount(form));
    }

    @When("I create a user account for {string} with the password {string}, the role of the kind {string} and the organizer {string}")
    public void createAccountWithOrganizer(String username, String password, String kind, String organizerName) {
        UserAccountForm form = form(username, password, role(kind).getId());
        form.setOrganizerId(organizer(organizerName).getId());
        run(() -> service.createAccount(form));
    }

    // When: changing

    @When("I disable the user account {string}")
    public void disable(String username) {
        run(() -> service.disable(accounts.get(username).getId()));
    }

    @When("I change the role of the user account {string} to the role of the kind {string}")
    public void changeRole(String username, String kind) {
        run(() -> service.changeRole(accounts.get(username).getId(), role(kind).getId()));
    }

    @When("I change the password of the user account {string} to {string}")
    public void changePassword(String username, String password) {
        PasswordChangeForm form = new PasswordChangeForm();
        form.setNewPassword(password);
        form.setConfirmedPassword(password);
        run(() -> service.changePassword(accounts.get(username).getId(), form));
    }

    @When("I change the links of the user account {string} to the customer {string} and no organizer")
    public void changeLinksToCustomer(String username, String customerName) {
        run(() -> service.changeLinks(accounts.get(username).getId(), customer(customerName).getId(), null));
    }

    @When("I change the links of the user account {string} to no customer and no organizer")
    public void removeLinks(String username) {
        run(() -> service.changeLinks(accounts.get(username).getId(), null, null));
    }

    // Then: the saved account of a creation

    @Then("the saved user account is named {string}")
    public void savedName(String username) {
        assertThat(savedAccount().getUsername()).isEqualTo(username);
    }

    @Then("the saved user account stores the password hash {string}")
    public void savedHash(String hash) {
        assertThat(savedAccount().getPasswordHash()).isEqualTo(hash);
    }

    @Then("the saved user account is enabled and has the role of the kind {string}")
    public void savedEnabledWithRole(String kind) {
        UserAccount saved = savedAccount();
        assertThat(saved.isEnabled()).isTrue();
        assertThat(saved.getRole()).isSameAs(role(kind));
    }

    // Then: rejections and what was saved

    @Then("the user account request is rejected with {string}")
    public void rejectedWith(String exceptionName) {
        assertThat(error).as("the request should have been rejected").isNotNull();
        assertThat(error.getClass().getSimpleName()).isEqualTo(exceptionName);
    }

    @Then("the user account request is rejected with {string} and a message containing {string}")
    public void rejectedWithMessage(String exceptionName, String text) {
        rejectedWith(exceptionName);
        assertThat(error).hasMessageContaining(text);
    }

    @Then("no user account is saved")
    public void noAccountSaved() {
        verify(userAccountRepository, never()).save(any());
    }

    @Then("the user account {string} was saved")
    public void accountWasSaved(String username) {
        assertNoError();
        verify(userAccountRepository).save(accounts.get(username));
    }

    // Then: sessions

    @Then("the sessions of {string} are ended")
    public void sessionsEnded(String username) {
        assertNoError();
        verify(sessionInvalidator).invalidateSessionsOf(username);
    }

    @Then("no session is ended")
    public void noSessionEnded() {
        verify(sessionInvalidator, never()).invalidateSessionsOf(anyString());
    }

    @Then("the session of {string} gets the permissions {string}")
    public void sessionGetsPermissions(String username, String permissionList) {
        assertNoError();
        verify(sessionPermissionUpdater).updatePermissions(username, permissions(permissionList));
    }

    @Then("no session permissions are updated")
    public void noPermissionsUpdated() {
        verify(sessionPermissionUpdater, never()).updatePermissions(anyString(), any());
    }

    // Then: the state of an account

    @Then("the user account {string} is disabled")
    public void accountDisabled(String username) {
        assertNoError();
        assertThat(accounts.get(username).isEnabled()).isFalse();
    }

    @Then("the user account {string} has the role of the kind {string}")
    public void accountHasRole(String username, String kind) {
        assertNoError();
        assertThat(accounts.get(username).getRole()).isSameAs(role(kind));
    }

    @Then("the user account {string} has the password hash {string}")
    public void accountHasHash(String username, String hash) {
        assertNoError();
        assertThat(accounts.get(username).getPasswordHash()).isEqualTo(hash);
    }

    @Then("the user account {string} is linked to the customer {string} and to no organizer")
    public void accountLinkedTo(String username, String customerName) {
        assertNoError();
        assertThat(accounts.get(username).getCustomer()).isSameAs(customer(customerName));
        assertThat(accounts.get(username).getOrganizer()).isNull();
    }

    @Then("the user account {string} is linked to no customer and to no organizer")
    public void accountHasNoLinks(String username) {
        assertNoError();
        assertThat(accounts.get(username).getCustomer()).isNull();
        assertThat(accounts.get(username).getOrganizer()).isNull();
    }

    @Then("the customer is not checked against other accounts")
    public void customerNotChecked() {
        verify(userAccountRepository, never()).existsByCustomerId(any());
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

    private static String roleName(String kind) {
        return switch (kind) {
            case "customer" -> Role.CUSTOMER;
            case "administrator" -> Role.ADMIN;
            case "event provider" -> Role.EVENT_PROVIDER;
            default -> throw new IllegalArgumentException("Unknown kind of role: " + kind);
        };
    }

    // The role of this kind, created and stored on first use
    private Role role(String kind) {
        return roles.computeIfAbsent(kind, k -> {
            Role role = Role.builder().id(UUID.randomUUID()).name(roleName(k)).build();
            when(roleRepository.findById(role.getId())).thenReturn(Optional.of(role));
            return role;
        });
    }

    private Customer customer(String name) {
        return customers.computeIfAbsent(name, n -> {
            Customer customer = Customer.builder().id(UUID.randomUUID()).build();
            when(customerRepository.findById(customer.getId())).thenReturn(Optional.of(customer));
            return customer;
        });
    }

    private EventOrganizer organizer(String name) {
        return organizers.computeIfAbsent(name, n -> {
            EventOrganizer organizer = EventOrganizer.builder().id(UUID.randomUUID()).build();
            when(eventOrganizerRepository.findById(organizer.getId())).thenReturn(Optional.of(organizer));
            return organizer;
        });
    }

    private static UserAccountForm form(String username, String password, UUID roleId) {
        return UserAccountForm.builder()
                .username(username).password(password).confirmPassword(password).roleId(roleId).build();
    }

    private UserAccount savedAccount() {
        assertNoError();
        ArgumentCaptor<UserAccount> captor = ArgumentCaptor.forClass(UserAccount.class);
        verify(userAccountRepository).save(captor.capture());
        return captor.getValue();
    }

    // "EVENT_VIEW, EVENT_CREATE" becomes a set of permissions
    private static EnumSet<Permissions> permissions(String list) {
        return Arrays.stream(list.split(","))
                .map(String::trim)
                .map(Permissions::valueOf)
                .collect(Collectors.toCollection(() -> EnumSet.noneOf(Permissions.class)));
    }
}