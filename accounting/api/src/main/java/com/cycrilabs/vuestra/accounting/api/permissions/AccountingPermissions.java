package com.cycrilabs.vuestra.accounting.api.permissions;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/**
 * Permissions of the accounting module, granted through roles and checked with
 * {@code @RolesAllowed}.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class AccountingPermissions {
    public static final String MODULE = "accounting";

    public static final String ACCOUNTS_CREATE = "accounting.accounts.create";
}
