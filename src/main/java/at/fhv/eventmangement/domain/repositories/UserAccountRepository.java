package at.fhv.eventmangement.domain.repositories;

import at.fhv.eventmangement.domain.IDs.UserAccountId;

import at.fhv.eventmangement.domain.IDs.EventOrganizerId;

import at.fhv.eventmangement.domain.IDs.CustomerId;

import at.fhv.eventmangement.domain.IDs.RoleId;
import at.fhv.eventmangement.domain.model.UserAccount;

import java.util.List;
import java.util.Optional;

public interface UserAccountRepository {
    UserAccount save(UserAccount account);
    Optional<UserAccount> findById(UserAccountId id);
    Optional<UserAccount> findByUsername(String username);
    List<UserAccount> findAll();
    List<UserAccount> findByRoleId(RoleId roleId);
    boolean existsByUsernameIgnoreCase(String username);

    long countByRoleId(RoleId roleId);
    long countEnabledByRoleId(RoleId roleId);

    boolean existsByCustomerId(CustomerId customerId);
    boolean existsByOrganizerId(EventOrganizerId organizerId);
}