package at.fhv.eventmangement.application.services.impl;

import at.fhv.eventmangement.domain.IDs.RoleId;
import at.fhv.eventmangement.application.dto.RoleDto;
import at.fhv.eventmangement.application.form.RoleForm;
import at.fhv.eventmangement.application.mappers.RoleMapper;
import at.fhv.eventmangement.application.services.RoleService;
import at.fhv.eventmangement.application.services.SessionPermissionUpdater;
import at.fhv.eventmangement.domain.exceptions.ProtectedRoleException;
import at.fhv.eventmangement.domain.exceptions.RoleAlreadyExistsException;
import at.fhv.eventmangement.domain.exceptions.RoleInUseException;
import at.fhv.eventmangement.domain.exceptions.RoleNotFoundException;
import at.fhv.eventmangement.domain.model.Permissions;
import at.fhv.eventmangement.domain.model.Role;
import at.fhv.eventmangement.domain.model.UserAccount;
import at.fhv.eventmangement.domain.repositories.RoleRepository;
import at.fhv.eventmangement.domain.repositories.UserAccountRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.util.EnumSet;
import java.util.List;
import java.util.Set;

@Validated
@Service
@Transactional(readOnly = true)
public class RoleServiceImpl implements RoleService {
    private final RoleRepository roleRepository;
    private final UserAccountRepository userAccountRepository;
    private final RoleMapper roleMapper;
    private final SessionPermissionUpdater sessionPermissionUpdater;

    public RoleServiceImpl(RoleRepository roleRepository,
                           UserAccountRepository userAccountRepository,
                           RoleMapper roleMapper,
                           SessionPermissionUpdater sessionPermissionUpdater) {
        this.roleMapper = roleMapper;
        this.roleRepository = roleRepository;
        this.userAccountRepository = userAccountRepository;
        this.sessionPermissionUpdater = sessionPermissionUpdater;
    }

    @Override
    public List<RoleDto> getAllRoles() {
        return roleRepository.findAll().stream().map(roleMapper::toDto).toList();
    }

    @Override
    public RoleDto getRole(RoleId id) throws RoleNotFoundException {
        return roleMapper.toDto(findRole(id));
    }

    @Override
    public List<Permissions> getAllPermissions() {
        return List.of(Permissions.values());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public RoleDto createRole(RoleForm form) throws RoleAlreadyExistsException {
        String name = form.getName().trim();
        if (roleRepository.existsByNameIgnoreCase(name)) {
            throw new RoleAlreadyExistsException();
        }

        Role role = Role.create()
                .setName(name)
                .setDescription(blankToNull(form.getDescription()))
                .setPermissions(toEnumSet(form.getPermissions()))
                .setBuiltIn(false);

        return roleMapper.toDto(roleRepository.save(role));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public RoleDto updateRole(RoleId id, RoleForm form) throws RoleNotFoundException, RoleAlreadyExistsException, ProtectedRoleException {
        Role role = findRole(id);
        String name = form.getName().trim();

        if (!role.getName().equalsIgnoreCase(name) && roleRepository.existsByNameIgnoreCase(name)) {
            throw new RoleAlreadyExistsException();
        }

        Set<Permissions> permissionsBefore = role.getPermissions() == null ? Set.of() : Set.copyOf(role.getPermissions());

        role.changeDetails(name, blankToNull(form.getDescription()));
        role.changePermissions(toEnumSet(form.getPermissions()));
        Role saved = roleRepository.save(role);

        // everyone with this role gets the new permissions on their next request
        if (!permissionsBefore.equals(role.getPermissions())) {
            for (UserAccount account : userAccountRepository.findByRoleId(id)) {
                sessionPermissionUpdater.updatePermissions(account.getUsername(), role.getPermissions());
            }
        }

        return roleMapper.toDto(saved);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteRole(RoleId id) throws ProtectedRoleException, RoleNotFoundException, RoleInUseException {
        Role role = findRole(id);
        if (role.isBuiltIn()) {
            throw new ProtectedRoleException("built-in roles cant be deleted");
        }
        if (userAccountRepository.countByRoleId(id) > 0) {
            throw new RoleInUseException();
        }
        roleRepository.deleteById(id);
    }

    private Role findRole(RoleId id) throws RoleNotFoundException {
        return roleRepository.findById(id).orElseThrow(RoleNotFoundException::new);
    }

    private static Set<Permissions> toEnumSet(Set<Permissions> permissions) {
        return permissions == null || permissions.isEmpty()
                ? EnumSet.noneOf(Permissions.class)
                : EnumSet.copyOf(permissions);
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}