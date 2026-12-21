package com.cycrilabs.vuestra.accounting.core.permissions;

import java.util.List;

import jakarta.enterprise.context.ApplicationScoped;

import com.cycrilabs.vuestra.access.api.permissions.boundary.PermissionProvider;
import com.cycrilabs.vuestra.access.api.permissions.entity.PermissionDefinition;
import com.cycrilabs.vuestra.accounting.api.permissions.AccountingPermissions;

@ApplicationScoped
class AccountingPermissionProvider implements PermissionProvider {
    @Override
    public List<PermissionDefinition> permissions() {
        return List.of(
                new PermissionDefinition(AccountingPermissions.ACCOUNTS_CREATE,
                        AccountingPermissions.MODULE, "Create accounts")
        );
    }
}
