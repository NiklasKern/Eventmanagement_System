package at.fhv.eventmangement.application.services;

import at.fhv.eventmangement.domain.IDs.RoleId;
import at.fhv.eventmangement.domain.IDs.EventOrganizerId;
import at.fhv.eventmangement.domain.IDs.CustomerId;
import at.fhv.eventmangement.application.dto.UserAccountDto;
import at.fhv.eventmangement.application.form.PasswordChangeForm;
import at.fhv.eventmangement.application.form.UserAccountForm;
import at.fhv.eventmangement.domain.IDs.UserAccountId;
import at.fhv.eventmangement.domain.exceptions.*;
import jakarta.validation.Valid;

import java.util.List;

public interface UserAccountService {
    List<UserAccountDto> getAllAccounts();

    UserAccountDto getAccount(UserAccountId id) throws UserAccountNotFoundException;

    UserAccountDto createAccount(@Valid UserAccountForm form)
            throws RoleNotFoundException, UserAccountAlreadyExistsException,
            CustomerNotFoundException, EventOrganizerNotFoundException, AccountAlreadyLinkedException;

    UserAccountDto changeRole(UserAccountId accountId, RoleId roleId)
            throws UserAccountNotFoundException, RoleNotFoundException, ProtectedRoleException;

    // customerId or organizerId null = remove the link
    UserAccountDto changeLinks(UserAccountId accountId, CustomerId customerId, EventOrganizerId organizerId)
            throws UserAccountNotFoundException, CustomerNotFoundException,
            EventOrganizerNotFoundException, AccountAlreadyLinkedException;

    void disable(UserAccountId accountId) throws UserAccountNotFoundException, ProtectedRoleException;

    void enable(UserAccountId accountId) throws UserAccountNotFoundException;

    void changePassword(UserAccountId accountId, @Valid PasswordChangeForm form) throws UserAccountNotFoundException;
}