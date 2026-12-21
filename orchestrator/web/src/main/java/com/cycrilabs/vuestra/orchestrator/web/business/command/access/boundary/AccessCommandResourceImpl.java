package com.cycrilabs.vuestra.orchestrator.web.business.command.access.boundary;

import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.access.api.roles.entity.CreateRoleDTO;
import com.cycrilabs.vuestra.access.api.roles.entity.RoleDTO;
import com.cycrilabs.vuestra.access.api.roles.entity.UpdateRoleDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.access.boundary.AccessCommandService;
import com.cycrilabs.vuestra.orchestrator.api.business.command.access.entity.AssignRoleDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.query.access.entity.RoleMemberDTO;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.command.access.boundary.AccessCommandResource;

@RequiredArgsConstructor
@RequestScoped
public class AccessCommandResourceImpl implements AccessCommandResource {
    private final AccessCommandService service;

    @Override
    public RoleDTO createRole(final CreateRoleDTO request) {
        return AccessErrors.answer(() -> service.createRole(request));
    }

    @Override
    public RoleDTO updateRole(final UUID id, final UpdateRoleDTO request) {
        return AccessErrors.answer(() -> service.updateRole(id, request));
    }

    @Override
    public void deleteRole(final UUID id) {
        AccessErrors.answer(() -> {
            service.deleteRole(id);
            return null;
        });
    }

    @Override
    public RoleMemberDTO assignRole(final UUID id, final AssignRoleDTO request) {
        return AccessErrors.answer(() -> service.assignRole(id, request));
    }

    @Override
    public void unassignRole(final UUID id, final UUID personId) {
        AccessErrors.answer(() -> {
            service.unassignRole(id, personId);
            return null;
        });
    }
}
