package com.cycrilabs.vuestra.nexus.core.permissions;

import java.util.List;

import jakarta.enterprise.context.ApplicationScoped;

import com.cycrilabs.vuestra.access.api.permissions.boundary.PermissionProvider;
import com.cycrilabs.vuestra.access.api.permissions.entity.PermissionDefinition;
import com.cycrilabs.vuestra.nexus.api.permissions.AiNexusPermissions;

@ApplicationScoped
class AiNexusPermissionProvider implements PermissionProvider {
    @Override
    public List<PermissionDefinition> permissions() {
        return List.of(
                new PermissionDefinition(AiNexusPermissions.CHAT_CREATE,
                        AiNexusPermissions.MODULE, "Chat with the AI assistant"),
                new PermissionDefinition(AiNexusPermissions.RECEIPTS_PARSE,
                        AiNexusPermissions.MODULE, "Create transactions from receipts")
        );
    }
}
