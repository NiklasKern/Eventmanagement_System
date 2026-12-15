package at.fhv.eventmangement.domain.repositories;

import at.fhv.eventmangement.domain.IDs.RoleId;

import at.fhv.eventmangement.domain.model.Role;

import java.util.List;
import java.util.Optional;

public interface RoleRepository {
    Role save(Role role);
    Optional<Role> findById(RoleId id);
    Optional<Role> findByName(String name);
    List<Role> findAll();
    void deleteById(RoleId id);
    boolean existsByNameIgnoreCase(String name);
}