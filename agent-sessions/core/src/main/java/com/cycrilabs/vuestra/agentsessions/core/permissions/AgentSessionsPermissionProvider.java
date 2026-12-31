package com.cycrilabs.vuestra.agentsessions.core.permissions;

import java.util.List;

import jakarta.enterprise.context.ApplicationScoped;

import com.cycrilabs.vuestra.access.api.permissions.boundary.PermissionProvider;
import com.cycrilabs.vuestra.access.api.permissions.entity.PermissionDefinition;
import com.cycrilabs.vuestra.agentsessions.api.permissions.AgentSessionsPermissions;

@ApplicationScoped
class AgentSessionsPermissionProvider implements PermissionProvider {
    @Override
    public List<PermissionDefinition> permissions() {
        return List.of(new PermissionDefinition(AgentSessionsPermissions.AGENT_SESSIONS_CREATE,
                AgentSessionsPermissions.MODULE, "Store sessions of AI agents"));
    }
}
