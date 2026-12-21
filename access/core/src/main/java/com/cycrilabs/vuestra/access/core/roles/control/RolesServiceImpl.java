package com.cycrilabs.vuestra.access.core.roles.control;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import jakarta.enterprise.context.RequestScoped;
import jakarta.transaction.Transactional;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.access.api.permissions.entity.PermissionDefinition;
import com.cycrilabs.vuestra.access.api.roles.boundary.InvalidRoleRequestException;
import com.cycrilabs.vuestra.access.api.roles.boundary.RolesService;
import com.cycrilabs.vuestra.access.api.roles.entity.CreateRoleDTO;
import com.cycrilabs.vuestra.access.api.roles.entity.RoleAssignmentDTO;
import com.cycrilabs.vuestra.access.api.roles.entity.RoleDTO;
import com.cycrilabs.vuestra.access.api.roles.entity.UpdateRoleDTO;
import com.cycrilabs.vuestra.access.core.permissions.control.PermissionCatalog;
import com.cycrilabs.vuestra.access.core.roles.boundary.RolesRepository;
import com.cycrilabs.vuestra.access.core.roles.entity.Role;
import com.cycrilabs.vuestra.access.core.roles.entity.RoleAssignment;
import com.cycrilabs.vuestra.security.ext.user.AuthenticatedUser;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;
import com.cycrilabs.vuestra.service.api.exception.DuplicateEntityKeyException;

@RequiredArgsConstructor
@RequestScoped
@Transactional(dontRollbackOn = { DataNotFoundException.class,
        DuplicateEntityKeyException.class, InvalidRoleRequestException.class })
public class RolesServiceImpl implements RolesService {
    private final RolesRepository repository;
    private final RolesMapper mapper;
    private final PermissionCatalog catalog;
    private final AuthenticatedUser authenticatedUser;

    @Override
    public List<RoleDTO> read() {
        final Map<UUID, Long> assignments = repository.countAssignmentsByRole();
        return repository.findAll().stream()
                .map(role -> mapper.toDTO(role, assignments.getOrDefault(role.getId(), 0L)))
                .toList();
    }

    @Override
    public RoleDTO read(final UUID id) throws DataNotFoundException {
        return toDTO(repository.findById(id));
    }

    @Override
    public RoleDTO create(final CreateRoleDTO dto)
            throws DuplicateEntityKeyException, InvalidRoleRequestException {
        final String name = dto.getName().strip();
        final String code = RoleRules.code(name);
        requireUnique(null, code, name);
        RoleRules.requireKnown(dto.getPermissions(), catalogKeys());

        final Role role = new Role();
        role.setCode(code);
        role.setName(name);
        role.setDescription(dto.getDescription());
        role.setPermissions(new HashSet<>(dto.getPermissions()));
        role.setCreator(authenticatedUser.getEmail());
        repository.persist(role);
        return mapper.toDTO(role, 0L);
    }

    @Override
    public RoleDTO update(final UUID id, final UpdateRoleDTO dto)
            throws DataNotFoundException, DuplicateEntityKeyException,
            InvalidRoleRequestException {
        final Role role = repository.findById(id);
        final String name = dto.getName().strip();
        RoleRules.requireRenamable(role, name);
        if (!role.isSystem()) {
            final String code = RoleRules.code(name);
            requireUnique(role.getId(), code, name);
            role.setCode(code);
            role.setName(name);
        }
        role.setDescription(dto.getDescription());
        if (!role.isAllPermissions()) {
            RoleRules.requireKnown(dto.getPermissions(), catalogKeys());
            role.getPermissions().clear();
            role.getPermissions().addAll(dto.getPermissions());
        }
        return toDTO(role);
    }

    @Override
    public void delete(final UUID id) throws DataNotFoundException, InvalidRoleRequestException {
        final Role role = repository.findById(id);
        RoleRules.requireDeletable(role);
        repository.remove(role);
    }

    @Override
    public List<RoleAssignmentDTO> readAssignments(final UUID id) throws DataNotFoundException {
        return repository.findAssignments(repository.findById(id)).stream()
                .map(mapper::toDTO)
                .toList();
    }

    @Override
    public RoleAssignmentDTO assign(final UUID id, final UUID personId)
            throws DataNotFoundException, InvalidRoleRequestException {
        final Role role = repository.findById(id);
        RoleRules.requireAssignable(role);
        final RoleAssignment assignment = repository.findAssignment(role, personId)
                .orElseGet(() -> {
                    final RoleAssignment created = new RoleAssignment();
                    created.setRole(role);
                    created.setPersonId(personId);
                    created.setCreator(authenticatedUser.getEmail());
                    repository.persist(created);
                    return created;
                });
        return mapper.toDTO(assignment);
    }

    @Override
    public void unassign(final UUID id, final UUID personId)
            throws DataNotFoundException, InvalidRoleRequestException {
        final Role role = repository.findById(id);
        final RoleAssignment assignment = repository.findAssignment(role, personId)
                .orElseThrow(() -> new DataNotFoundException(
                        "The role is not assigned to the person."));
        RoleRules.requireUnassignable(role, repository.countAssignments(role));
        repository.remove(assignment);
    }

    private RoleDTO toDTO(final Role role) {
        return mapper.toDTO(role, repository.countAssignments(role));
    }

    private void requireUnique(final UUID id, final String code, final String name)
            throws DuplicateEntityKeyException {
        if (repository.existsOther(id, code, name)) {
            throw new DuplicateEntityKeyException("A role with this name already exists.");
        }
    }

    private Set<String> catalogKeys() {
        return catalog.permissions().stream()
                .map(PermissionDefinition::key)
                .collect(Collectors.toSet());
    }
}
