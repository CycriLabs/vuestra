package com.cycrilabs.vuestra.orchestrator.core.business.command.access.boundary;

import java.util.UUID;

import jakarta.annotation.security.RolesAllowed;
import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.access.api.permissions.entity.AccessPermissions;
import com.cycrilabs.vuestra.access.api.roles.boundary.InvalidRoleRequestException;
import com.cycrilabs.vuestra.access.api.roles.boundary.RolesService;
import com.cycrilabs.vuestra.access.api.roles.entity.CreateRoleDTO;
import com.cycrilabs.vuestra.access.api.roles.entity.RoleAssignmentDTO;
import com.cycrilabs.vuestra.access.api.roles.entity.RoleDTO;
import com.cycrilabs.vuestra.access.api.roles.entity.UpdateRoleDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.access.boundary.AccessCommandService;
import com.cycrilabs.vuestra.orchestrator.api.business.command.access.entity.AssignRoleDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.query.access.entity.RoleMemberDTO;
import com.cycrilabs.vuestra.orchestrator.core.business.query.access.control.RoleMembers;
import com.cycrilabs.vuestra.persons.api.persons.boundary.PersonsService;
import com.cycrilabs.vuestra.persons.api.persons.entity.PersonDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;
import com.cycrilabs.vuestra.service.api.exception.DuplicateEntityKeyException;

@RequiredArgsConstructor
@RequestScoped
@RolesAllowed(AccessPermissions.ROLES_MANAGE)
public class AccessCommandServiceImpl implements AccessCommandService {
    private final RolesService rolesService;
    private final PersonsService personsService;

    @Override
    public RoleDTO createRole(final CreateRoleDTO request)
            throws DuplicateEntityKeyException, InvalidRoleRequestException {
        return rolesService.create(request);
    }

    @Override
    public RoleDTO updateRole(final UUID id, final UpdateRoleDTO request)
            throws DataNotFoundException, DuplicateEntityKeyException,
            InvalidRoleRequestException {
        return rolesService.update(id, request);
    }

    @Override
    public void deleteRole(final UUID id)
            throws DataNotFoundException, InvalidRoleRequestException {
        rolesService.delete(id);
    }

    @Override
    public RoleMemberDTO assignRole(final UUID id, final AssignRoleDTO request)
            throws DataNotFoundException, InvalidRoleRequestException {
        final PersonDTO person = personsService.read(request.getPersonId());
        final RoleAssignmentDTO assignment = rolesService.assign(id, person.getId());
        return RoleMembers.toMember(assignment, person);
    }

    @Override
    public void unassignRole(final UUID id, final UUID personId)
            throws DataNotFoundException, InvalidRoleRequestException {
        rolesService.unassign(id, personId);
    }
}
