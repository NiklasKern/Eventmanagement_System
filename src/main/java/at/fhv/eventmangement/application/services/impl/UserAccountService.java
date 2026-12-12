package at.fhv.eventmangement.application.services.impl;

import at.fhv.eventmangement.application.dto.UserAccountDto;
import at.fhv.eventmangement.application.form.PasswordChangeForm;
import at.fhv.eventmangement.application.form.UserAccountForm;
import at.fhv.eventmangement.domain.exceptions.*;
import jakarta.validation.Valid;

import java.util.List;
import java.util.UUID;

public interface UserAccountService {
    List<UserAccountDto> getAllAccounts();

    UserAccountDto getAccount(UUID id) throws UserAccountNotFoundException;

    UserAccountDto createAccount(@Valid UserAccountForm form)
            throws RoleNotFoundException, UserAccountAlreadyExistsException,
            CustomerNotFoundException, EventOrganizerNotFoundException, AccountAlreadyLinkedException;

    UserAccountDto changeRole(UUID accountId, UUID roleId)
            throws UserAccountNotFoundException, RoleNotFoundException, ProtectedRoleException;

    // customerId or organizerId null = remove the link
    UserAccountDto changeLinks(UUID accountId, UUID customerId, UUID organizerId)
            throws UserAccountNotFoundException, CustomerNotFoundException,
            EventOrganizerNotFoundException, AccountAlreadyLinkedException;

    void disable(UUID accountId) throws UserAccountNotFoundException, ProtectedRoleException;

    void enable(UUID accountId) throws UserAccountNotFoundException;

    void changePassword(UUID accountId, @Valid PasswordChangeForm form) throws UserAccountNotFoundException;
}