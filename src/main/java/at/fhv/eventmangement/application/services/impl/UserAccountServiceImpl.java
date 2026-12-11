package at.fhv.eventmangement.application.services.impl;

import at.fhv.eventmangement.domain.IDs.RoleId;
import at.fhv.eventmangement.domain.IDs.EventOrganizerId;
import at.fhv.eventmangement.domain.IDs.CustomerId;
import at.fhv.eventmangement.application.dto.UserAccountDto;
import at.fhv.eventmangement.application.form.PasswordChangeForm;
import at.fhv.eventmangement.application.form.UserAccountForm;
import at.fhv.eventmangement.application.mappers.UserAccountMapper;
import at.fhv.eventmangement.application.services.PasswordHasher;
import at.fhv.eventmangement.application.services.SessionInvalidator;
import at.fhv.eventmangement.application.services.SessionPermissionUpdater;
import at.fhv.eventmangement.application.services.UserAccountService;
import at.fhv.eventmangement.domain.IDs.UserAccountId;
import at.fhv.eventmangement.domain.exceptions.*;
import at.fhv.eventmangement.domain.model.Customer;
import at.fhv.eventmangement.domain.model.EventOrganizer;
import at.fhv.eventmangement.domain.model.Role;
import at.fhv.eventmangement.domain.model.UserAccount;
import at.fhv.eventmangement.domain.model.UserAccountBuilder;
import at.fhv.eventmangement.domain.repositories.CustomerRepository;
import at.fhv.eventmangement.domain.repositories.EventOrganizerRepository;
import at.fhv.eventmangement.domain.repositories.RoleRepository;
import at.fhv.eventmangement.domain.repositories.UserAccountRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.util.List;

@Validated
@Service
@Transactional(readOnly = true)
public class UserAccountServiceImpl implements UserAccountService {
    private final UserAccountRepository userAccountRepository;
    private final RoleRepository roleRepository;
    private final CustomerRepository customerRepository;
    private final EventOrganizerRepository eventOrganizerRepository;
    private final PasswordHasher passwordHasher;
    private final UserAccountMapper userAccountMapper;
    private final SessionInvalidator sessionInvalidator;
    private final SessionPermissionUpdater sessionPermissionUpdater;

    public UserAccountServiceImpl(UserAccountRepository userAccountRepository,
                                  RoleRepository roleRepository,
                                  CustomerRepository customerRepository,
                                  EventOrganizerRepository eventOrganizerRepository,
                                  PasswordHasher passwordHasher,
                                  UserAccountMapper userAccountMapper,
                                  SessionInvalidator sessionInvalidator,
                                  SessionPermissionUpdater sessionPermissionUpdater) {
        this.customerRepository = customerRepository;
        this.userAccountRepository = userAccountRepository;
        this.roleRepository = roleRepository;
        this.eventOrganizerRepository = eventOrganizerRepository;
        this.passwordHasher = passwordHasher;
        this.userAccountMapper = userAccountMapper;
        this.sessionInvalidator = sessionInvalidator;
        this.sessionPermissionUpdater = sessionPermissionUpdater;
    }

    @Override
    public List<UserAccountDto> getAllAccounts() {
        return userAccountRepository.findAll().stream().map(this::toAccountDto).toList();
    }

    @Override
    public UserAccountDto getAccount(UserAccountId id) throws UserAccountNotFoundException {
        return toAccountDto(findAccount(id));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public UserAccountDto createAccount(UserAccountForm form) throws UserAccountAlreadyExistsException, RoleNotFoundException,
            CustomerNotFoundException, EventOrganizerNotFoundException, AccountAlreadyLinkedException {

        String username = UserAccount.normalizeUsername(form.getUsername());

        if (userAccountRepository.existsByUsernameIgnoreCase(username)) {
            throw new UserAccountAlreadyExistsException();
        }

        Role role = roleRepository.findById(new RoleId(form.getRoleId())).orElseThrow(RoleNotFoundException::new);

        // new account → nothing is linked yet
        CustomerId customerId = linkableCustomerId(form.getCustomerId() == null ? null : new CustomerId(form.getCustomerId()), null);
        EventOrganizerId organizerId = linkableOrganizerId(form.getOrganizerId() == null ? null : new EventOrganizerId(form.getOrganizerId()), null);

        UserAccount account = UserAccountBuilder.userAccount()
                .username(username)
                .passwordHash(passwordHasher.hash(form.getPassword()))
                .enabled(true)
                .roleId(role.getId())
                .customerId(customerId)
                .organizerId(organizerId)
                .build();

        return userAccountMapper.toDto(userAccountRepository.save(account), role);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public UserAccountDto changeRole(UserAccountId accountId, RoleId roleId) throws UserAccountNotFoundException, RoleNotFoundException, ProtectedRoleException {
        UserAccount account = findAccount(accountId);
        Role newRole = roleRepository.findById(roleId).orElseThrow(RoleNotFoundException::new);

        if (!newRole.isAdmin()) {
            ensureNotLastAdmin(account);
        }
        account.changeRole(newRole.getId());
        UserAccount saved = userAccountRepository.save(account);

        // logged-in user gets the permissions of the new role on the next request, no new login needed
        sessionPermissionUpdater.updatePermissions(account.getUsername(), newRole.getPermissions());

        return userAccountMapper.toDto(saved, newRole);
    }

    // Links are read from the database on every request, so the user does not need to log in again
    @Override
    @Transactional(rollbackFor = Exception.class)
    public UserAccountDto changeLinks(UserAccountId accountId, CustomerId customerId, EventOrganizerId organizerId)
            throws UserAccountNotFoundException, CustomerNotFoundException,
            EventOrganizerNotFoundException, AccountAlreadyLinkedException {
        UserAccount account = findAccount(accountId);

        CustomerId linkedCustomerId = linkableCustomerId(customerId, account);
        EventOrganizerId linkedOrganizerId = linkableOrganizerId(organizerId, account);

        account.changeLinks(linkedCustomerId, linkedOrganizerId);
        return toAccountDto(userAccountRepository.save(account));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void disable(UserAccountId accountId) throws UserAccountNotFoundException, ProtectedRoleException {
        UserAccount account = findAccount(accountId);
        ensureNotLastAdmin(account);
        account.disable();
        userAccountRepository.save(account);

        // a disabled user must lose access immediately, not only when the session times out
        sessionInvalidator.invalidateSessionsOf(account.getUsername());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void enable(UserAccountId accountId) throws UserAccountNotFoundException {
        UserAccount account = findAccount(accountId);
        account.enable();
        userAccountRepository.save(account);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void changePassword(UserAccountId accountId, PasswordChangeForm form) throws UserAccountNotFoundException {
        UserAccount account = findAccount(accountId);
        account.changePasswordHash(passwordHasher.hash(form.getNewPassword()));
        userAccountRepository.save(account);

        // whoever is logged in with the old password gets logged out
        sessionInvalidator.invalidateSessionsOf(account.getUsername());
    }

    // Customer to link (null = no customer). A customer can only belong to one account
    private CustomerId linkableCustomerId(CustomerId customerId, UserAccount existingAccount)
            throws CustomerNotFoundException, AccountAlreadyLinkedException {
        if (customerId == null) {
            return null;
        }
        Customer customer = customerRepository.findById(customerId).orElseThrow(CustomerNotFoundException::new);

        boolean alreadyLinkedToThisAccount = existingAccount != null && existingAccount.isLinkedToCustomer(customerId);
        if (!alreadyLinkedToThisAccount && userAccountRepository.existsByCustomerId(customerId)) {
            throw new AccountAlreadyLinkedException("This customer is already linked to another account");
        }
        return customer.getId();
    }

    // Same for organizers
    private EventOrganizerId linkableOrganizerId(EventOrganizerId organizerId, UserAccount existingAccount)
            throws EventOrganizerNotFoundException, AccountAlreadyLinkedException {
        if (organizerId == null) {
            return null;
        }
        EventOrganizer organizer = eventOrganizerRepository.findById(organizerId)
                .orElseThrow(EventOrganizerNotFoundException::new);

        boolean alreadyLinkedToThisAccount = existingAccount != null && existingAccount.isLinkedToOrganizer(organizerId);
        if (!alreadyLinkedToThisAccount && userAccountRepository.existsByOrganizerId(organizerId)) {
            throw new AccountAlreadyLinkedException("This event organizer is already linked to another account");
        }
        return organizer.getId();
    }

    private void ensureNotLastAdmin(UserAccount account) throws ProtectedRoleException {
        Role role = roleOf(account);
        if (account.isEnabledAdmin(role)) {
            long enabledAdmins = userAccountRepository.countEnabledByRoleId(role.getId());
            account.ensureNotLastAdmin(role, enabledAdmins);
        }
    }

    private Role roleOf(UserAccount account) {
        return roleRepository.findById(account.getRoleId())
                .orElseThrow(() -> new IllegalStateException("No role for account " + account.getUsername()));
    }

    private UserAccountDto toAccountDto(UserAccount account) {
        return userAccountMapper.toDto(account, roleOf(account));
    }

    private UserAccount findAccount(UserAccountId id) throws UserAccountNotFoundException {
        return userAccountRepository.findById(id)
                .orElseThrow(() -> new UserAccountNotFoundException("User account does not exist"));
    }
}