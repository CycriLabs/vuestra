package com.cycrilabs.vuestra.orchestrator.api.business.command.access.boundary;

import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import com.cycrilabs.vuestra.access.api.roles.boundary.InvalidRoleRequestException;
import com.cycrilabs.vuestra.access.api.roles.entity.CreateRoleDTO;
import com.cycrilabs.vuestra.access.api.roles.entity.RoleDTO;
import com.cycrilabs.vuestra.access.api.roles.entity.UpdateRoleDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.access.entity.AssignRoleDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.query.access.entity.RoleMemberDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;
import com.cycrilabs.vuestra.service.api.exception.DuplicateEntityKeyException;

/**
 * Role administration; requires {@code access.roles.manage}. The commands call the access
 * module directly, without a process: it checks the rules itself.
 */
public interface AccessCommandService {
    RoleDTO createRole(@NotNull @Valid CreateRoleDTO request)
            throws DuplicateEntityKeyException, InvalidRoleRequestException;

    RoleDTO updateRole(UUID id, @NotNull @Valid UpdateRoleDTO request)
            throws DataNotFoundException, DuplicateEntityKeyException,
            InvalidRoleRequestException;

    void deleteRole(UUID id) throws DataNotFoundException, InvalidRoleRequestException;

    /**
     * Assigns the role to an existing person.
     */
    RoleMemberDTO assignRole(UUID id, @NotNull @Valid AssignRoleDTO request)
            throws DataNotFoundException, InvalidRoleRequestException;

    void unassignRole(UUID id, UUID personId)
            throws DataNotFoundException, InvalidRoleRequestException;
}
