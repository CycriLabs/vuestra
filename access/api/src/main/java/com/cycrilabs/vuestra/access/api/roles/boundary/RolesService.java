package com.cycrilabs.vuestra.access.api.roles.boundary;

import java.util.List;
import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import com.cycrilabs.vuestra.access.api.roles.entity.CreateRoleDTO;
import com.cycrilabs.vuestra.access.api.roles.entity.RoleAssignmentDTO;
import com.cycrilabs.vuestra.access.api.roles.entity.RoleDTO;
import com.cycrilabs.vuestra.access.api.roles.entity.UpdateRoleDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;
import com.cycrilabs.vuestra.service.api.exception.DuplicateEntityKeyException;

/**
 * Maintains roles and their assignments. Callers check {@code access.roles.manage}.
 */
public interface RolesService {
    /**
     * All roles: system roles first, then by name.
     */
    List<RoleDTO> read();

    RoleDTO read(UUID id) throws DataNotFoundException;

    /**
     * Creates a role with the code derived from its name.
     *
     * @throws DuplicateEntityKeyException if a role with the same name or code exists
     * @throws InvalidRoleRequestException if a permission is not in the catalog or the name has
     *                                     no letters or digits
     */
    RoleDTO create(@NotNull @Valid CreateRoleDTO dto)
            throws DuplicateEntityKeyException, InvalidRoleRequestException;

    /**
     * Changes name, description and permissions of a role.
     *
     * @throws InvalidRoleRequestException if a system role would be renamed or a permission is
     *                                     not in the catalog
     */
    RoleDTO update(UUID id, @NotNull @Valid UpdateRoleDTO dto)
            throws DataNotFoundException, DuplicateEntityKeyException,
            InvalidRoleRequestException;

    /**
     * Deletes a role with its assignments.
     *
     * @throws InvalidRoleRequestException for system roles
     */
    void delete(UUID id) throws DataNotFoundException, InvalidRoleRequestException;

    /**
     * The assignments of a role, oldest first.
     */
    List<RoleAssignmentDTO> readAssignments(UUID id) throws DataNotFoundException;

    /**
     * Assigns the role to the person; assigning it again changes nothing.
     *
     * @throws InvalidRoleRequestException if the role applies to every person anyway
     */
    RoleAssignmentDTO assign(UUID id, @NotNull UUID personId)
            throws DataNotFoundException, InvalidRoleRequestException;

    /**
     * Removes the role from the person.
     *
     * @throws DataNotFoundException       if the role is not assigned to the person
     * @throws InvalidRoleRequestException if the person is the last administrator
     */
    void unassign(UUID id, UUID personId)
            throws DataNotFoundException, InvalidRoleRequestException;
}
