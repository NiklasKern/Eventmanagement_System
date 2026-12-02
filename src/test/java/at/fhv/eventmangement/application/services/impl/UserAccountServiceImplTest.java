package at.fhv.eventmangement.application.services.impl;

import at.fhv.eventmangement.application.form.PasswordChangeForm;
import at.fhv.eventmangement.application.form.UserAccountForm;
import at.fhv.eventmangement.application.mappers.UserAccountMapper;
import at.fhv.eventmangement.application.services.PasswordHasher;
import at.fhv.eventmangement.application.services.SessionInvalidator;
import at.fhv.eventmangement.application.services.SessionPermissionUpdater;
import at.fhv.eventmangement.domain.IDs.CustomerId;
import at.fhv.eventmangement.domain.IDs.EventOrganizerId;
import at.fhv.eventmangement.domain.IDs.RoleId;
import at.fhv.eventmangement.domain.IDs.UserAccountId;
import at.fhv.eventmangement.domain.exceptions.AccountAlreadyLinkedException;
import at.fhv.eventmangement.domain.exceptions.ProtectedRoleException;
import at.fhv.eventmangement.domain.exceptions.UserAccountAlreadyExistsException;
import at.fhv.eventmangement.domain.model.Customer;
import at.fhv.eventmangement.domain.model.EventOrganizer;
import at.fhv.eventmangement.domain.model.Permissions;
import at.fhv.eventmangement.domain.model.Role;
import at.fhv.eventmangement.domain.model.UserAccount;
import at.fhv.eventmangement.domain.repositories.CustomerRepository;
import at.fhv.eventmangement.domain.repositories.EventOrganizerRepository;
import at.fhv.eventmangement.domain.repositories.RoleRepository;
import at.fhv.eventmangement.domain.repositories.UserAccountRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.EnumSet;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserAccountServiceImplTest {

    @Mock private UserAccountRepository userAccountRepository;
    @Mock private RoleRepository roleRepository;
    @Mock private CustomerRepository customerRepository;
    @Mock private EventOrganizerRepository eventOrganizerRepository;
    @Mock private PasswordHasher passwordHasher;
    @Mock private UserAccountMapper userAccountMapper;
    @Mock private SessionInvalidator sessionInvalidator;
    @Mock private SessionPermissionUpdater sessionPermissionUpdater;

    @InjectMocks
    private UserAccountServiceImpl service;

    private static Role role(String name) {
        return Role.create().setId(new RoleId(UUID.randomUUID())).setName(name);
    }

    private static UserAccount account(Role role) {
        return UserAccount.create().setId(new UserAccountId(UUID.randomUUID())).setUsername("someone").setEnabled(true).setRole(role);
    }

    private static UserAccountForm form(String username, RoleId roleId) {
        return UserAccountForm.builder()
                .username(username).password("Secret#2026").confirmPassword("Secret#2026").roleId(roleId.id()).build();
    }

    @Test
    void createAccount_storesOnlyTheHash_andLowercaseUsername() throws Exception {
        Role customer = role(Role.CUSTOMER);
        when(roleRepository.findById(customer.getId())).thenReturn(Optional.of(customer));
        when(passwordHasher.hash("Secret#2026")).thenReturn("$argon2id$fake");
        when(userAccountRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        service.createAccount(form("  Anna ", customer.getId()));

        ArgumentCaptor<UserAccount> captor = ArgumentCaptor.forClass(UserAccount.class);
        verify(userAccountRepository).save(captor.capture());
        assertThat(captor.getValue().getUsername()).isEqualTo("anna");
        assertThat(captor.getValue().getPasswordHash()).isEqualTo("$argon2id$fake");
        assertThat(captor.getValue().isEnabled()).isTrue();
        assertThat(captor.getValue().getRole()).isSameAs(customer);
    }

    @Test
    void createAccount_rejectsTakenUsername() {
        when(userAccountRepository.existsByUsernameIgnoreCase("anna")).thenReturn(true);

        assertThatThrownBy(() -> service.createAccount(form("Anna", new RoleId(UUID.randomUUID()))))
                .isInstanceOf(UserAccountAlreadyExistsException.class);
        verify(userAccountRepository, never()).save(any());
    }

    @Test
    void createAccount_rejectsCustomerThatIsAlreadyLinked() {
        Role customerRole = role(Role.CUSTOMER);
        Customer linkedCustomer = Customer.create().setId(new CustomerId(UUID.randomUUID()));
        when(roleRepository.findById(customerRole.getId())).thenReturn(Optional.of(customerRole));
        when(customerRepository.findById(linkedCustomer.getId())).thenReturn(Optional.of(linkedCustomer));
        when(userAccountRepository.existsByCustomerId(linkedCustomer.getId())).thenReturn(true);

        UserAccountForm form = form("second-login", customerRole.getId());
        form.setCustomerId(linkedCustomer.getId().id());

        assertThatThrownBy(() -> service.createAccount(form))
                .isInstanceOf(AccountAlreadyLinkedException.class)
                .hasMessageContaining("customer");
        verify(userAccountRepository, never()).save(any());
    }

    @Test
    void createAccount_rejectsOrganizerThatIsAlreadyLinked() {
        Role providerRole = role(Role.EVENT_PROVIDER);
        EventOrganizer linkedOrganizer = EventOrganizer.create().setId(new EventOrganizerId(UUID.randomUUID()));
        when(roleRepository.findById(providerRole.getId())).thenReturn(Optional.of(providerRole));
        when(eventOrganizerRepository.findById(linkedOrganizer.getId())).thenReturn(Optional.of(linkedOrganizer));
        when(userAccountRepository.existsByOrganizerId(linkedOrganizer.getId())).thenReturn(true);

        UserAccountForm form = form("second-provider", providerRole.getId());
        form.setOrganizerId(linkedOrganizer.getId().id());

        assertThatThrownBy(() -> service.createAccount(form))
                .isInstanceOf(AccountAlreadyLinkedException.class)
                .hasMessageContaining("organizer");
        verify(userAccountRepository, never()).save(any());
    }

    @Test
    void disable_refusesTheLastEnabledAdmin() {
        UserAccount admin = account(role(Role.ADMIN));
        when(userAccountRepository.findById(admin.getId())).thenReturn(Optional.of(admin));
        when(userAccountRepository.countEnabledByRoleId(admin.getRole().getId())).thenReturn(1L);

        assertThatThrownBy(() -> service.disable(admin.getId()))
                .isInstanceOf(ProtectedRoleException.class);
        verify(userAccountRepository, never()).save(any());
        verify(sessionInvalidator, never()).invalidateSessionsOf(anyString());
    }

    @Test
    void disable_allowsAnAdminWhenAnotherOneRemains() throws Exception {
        UserAccount admin = account(role(Role.ADMIN));
        when(userAccountRepository.findById(admin.getId())).thenReturn(Optional.of(admin));
        when(userAccountRepository.countEnabledByRoleId(admin.getRole().getId())).thenReturn(2L);

        service.disable(admin.getId());

        assertThat(admin.isEnabled()).isFalse();
        verify(userAccountRepository).save(admin);
        verify(sessionInvalidator).invalidateSessionsOf("someone");
    }

    @Test
    void disable_normalAccount_needsNoAdminCheck_andEndsItsSessions() throws Exception {
        UserAccount anna = account(role(Role.CUSTOMER));
        when(userAccountRepository.findById(anna.getId())).thenReturn(Optional.of(anna));

        service.disable(anna.getId());

        assertThat(anna.isEnabled()).isFalse();
        verify(sessionInvalidator).invalidateSessionsOf("someone");
    }

    @Test
    void changeRole_refusesToDemoteTheLastEnabledAdmin() {
        UserAccount admin = account(role(Role.ADMIN));
        Role customer = role(Role.CUSTOMER);
        when(userAccountRepository.findById(admin.getId())).thenReturn(Optional.of(admin));
        when(roleRepository.findById(customer.getId())).thenReturn(Optional.of(customer));
        when(userAccountRepository.countEnabledByRoleId(admin.getRole().getId())).thenReturn(1L);

        assertThatThrownBy(() -> service.changeRole(admin.getId(), customer.getId()))
                .isInstanceOf(ProtectedRoleException.class);
        verify(sessionPermissionUpdater, never()).updatePermissions(anyString(), any());
        verify(sessionInvalidator, never()).invalidateSessionsOf(anyString());
    }

    @Test
    void changeRole_updatesPermissionsWithoutLogout() throws Exception {
        UserAccount anna = account(role(Role.CUSTOMER));
        Role provider = Role.create().setId(new RoleId(UUID.randomUUID())).setName(Role.EVENT_PROVIDER)
                .setPermissions(EnumSet.of(Permissions.EVENT_VIEW, Permissions.EVENT_CREATE));
        when(userAccountRepository.findById(anna.getId())).thenReturn(Optional.of(anna));
        when(roleRepository.findById(provider.getId())).thenReturn(Optional.of(provider));
        when(userAccountRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        service.changeRole(anna.getId(), provider.getId());

        assertThat(anna.getRole()).isSameAs(provider);
        verify(sessionPermissionUpdater).updatePermissions("someone",
                EnumSet.of(Permissions.EVENT_VIEW, Permissions.EVENT_CREATE));
        verify(sessionInvalidator, never()).invalidateSessionsOf(anyString());
    }

    @Test
    void changePassword_logsOutTheAccount() throws Exception {
        UserAccount anna = account(role(Role.CUSTOMER));
        when(userAccountRepository.findById(anna.getId())).thenReturn(Optional.of(anna));
        when(passwordHasher.hash("Changed#2026")).thenReturn("$argon2id$new");

        PasswordChangeForm form = new PasswordChangeForm();
        form.setNewPassword("Changed#2026");
        form.setConfirmedPassword("Changed#2026");

        service.changePassword(anna.getId(), form);

        assertThat(anna.getPasswordHash()).isEqualTo("$argon2id$new");
        verify(sessionInvalidator).invalidateSessionsOf("someone");
    }

    @Test
    void changeLinks_linksAFreeCustomer() throws Exception {
        UserAccount anna = account(role(Role.CUSTOMER));
        Customer customer = Customer.create().setId(new CustomerId(UUID.randomUUID()));
        when(userAccountRepository.findById(anna.getId())).thenReturn(Optional.of(anna));
        when(customerRepository.findById(customer.getId())).thenReturn(Optional.of(customer));
        when(userAccountRepository.existsByCustomerId(customer.getId())).thenReturn(false);

        service.changeLinks(anna.getId(), customer.getId(), null);

        assertThat(anna.getCustomer()).isSameAs(customer);
        assertThat(anna.getOrganizer()).isNull();
        verify(userAccountRepository).save(anna);
    }

    @Test
    void changeLinks_keepingTheOwnCustomer_isAllowed() throws Exception {
        Customer customer = Customer.create().setId(new CustomerId(UUID.randomUUID()));
        UserAccount anna = UserAccount.create().setId(new UserAccountId(UUID.randomUUID())).setUsername("anna")
                .setRole(role(Role.CUSTOMER)).setCustomer(customer);
        when(userAccountRepository.findById(anna.getId())).thenReturn(Optional.of(anna));
        when(customerRepository.findById(customer.getId())).thenReturn(Optional.of(customer));

        service.changeLinks(anna.getId(), customer.getId(), null);

        assertThat(anna.getCustomer()).isSameAs(customer);
        // own link → no "already linked" check needed
        verify(userAccountRepository, never()).existsByCustomerId(any());
    }

    @Test
    void changeLinks_rejectsCustomerOfAnotherAccount() {
        UserAccount anna = account(role(Role.CUSTOMER));
        Customer taken = Customer.create().setId(new CustomerId(UUID.randomUUID()));
        when(userAccountRepository.findById(anna.getId())).thenReturn(Optional.of(anna));
        when(customerRepository.findById(taken.getId())).thenReturn(Optional.of(taken));
        when(userAccountRepository.existsByCustomerId(taken.getId())).thenReturn(true);

        assertThatThrownBy(() -> service.changeLinks(anna.getId(), taken.getId(), null))
                .isInstanceOf(AccountAlreadyLinkedException.class);
        verify(userAccountRepository, never()).save(any());
    }

    @Test
    void changeLinks_nullRemovesTheLinks() throws Exception {
        UserAccount provider = UserAccount.create().setId(new UserAccountId(UUID.randomUUID())).setUsername("provider")
                .setRole(role(Role.EVENT_PROVIDER))
                .setOrganizer(EventOrganizer.create().setId(new EventOrganizerId(UUID.randomUUID())));
        when(userAccountRepository.findById(provider.getId())).thenReturn(Optional.of(provider));

        service.changeLinks(provider.getId(), null, null);

        assertThat(provider.getCustomer()).isNull();
        assertThat(provider.getOrganizer()).isNull();
        verify(userAccountRepository).save(provider);
    }
}