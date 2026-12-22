package com.cycrilabs.vuestra.orchestrator.web.business.query.access.boundary;

import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.access.api.permissions.entity.PermissionDefinition;
import com.cycrilabs.vuestra.access.api.roles.entity.RoleDTO;
import com.cycrilabs.vuestra.acl.ext.dto.PrincipalDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.query.access.boundary.AccessQueryService;
import com.cycrilabs.vuestra.orchestrator.api.business.query.access.boundary.PrincipalsQueryService;
import com.cycrilabs.vuestra.orchestrator.api.business.query.access.entity.RoleMemberDTO;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.query.access.boundary.AccessQueryResource;
import com.cycrilabs.vuestra.orchestrator.web.business.command.access.boundary.AccessErrors;
import com.cycrilabs.vuestra.service.api.common.ListDTO;

@RequiredArgsConstructor
@RequestScoped
public class AccessQueryResourceImpl implements AccessQueryResource {
    private final AccessQueryService service;
    private final PrincipalsQueryService principalsService;

    @Override
    public ListDTO<PermissionDefinition> readPermissions() {
        return service.readPermissions();
    }

    @Override
    public ListDTO<RoleDTO> readRoles() {
        return service.readRoles();
    }

    @Override
    public RoleDTO readRole(final UUID id) {
        return AccessErrors.answer(() -> service.readRole(id));
    }

    @Override
    public ListDTO<RoleMemberDTO> readRoleMembers(final UUID id) {
        return AccessErrors.answer(() -> service.readRoleMembers(id));
    }

    @Override
    public ListDTO<PrincipalDTO> searchPrincipals(final String search) {
        return principalsService.search(search);
    }
}
