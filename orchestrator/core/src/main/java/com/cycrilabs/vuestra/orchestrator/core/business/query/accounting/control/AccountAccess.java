package com.cycrilabs.vuestra.orchestrator.core.business.query.accounting.control;

import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.access.boundary.AccountAccessService;
import com.cycrilabs.vuestra.acl.ext.context.AccessContext;
import com.cycrilabs.vuestra.acl.ext.entity.Permission;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.access.CurrentAccessContext;
import com.cycrilabs.vuestra.service.api.exception.AccessDeniedException;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;
import com.cycrilabs.vuestra.service.api.exception.NoSuchEntityException;

/**
 * Checks the access of the current request to accounts and their data, before queries and before
 * processes start; process tasks then work without checks. Users that may not read the account
 * get a {@link NoSuchEntityException} (404), users that may read it but lack the required
 * permission an {@link AccessDeniedException} (403).
 */
@RequiredArgsConstructor
@RequestScoped
public class AccountAccess {
    private final AccountAccessService accountAccessService;
    private final CurrentAccessContext currentAccessContext;

    /**
     * The access context of the current request.
     */
    public AccessContext context() {
        return currentAccessContext.get();
    }

    /**
     * Require a permission on the account.
     */
    public void requireAccount(final UUID accountId, final Permission required) {
        try {
            accountAccessService.requireAccount(accountId, context(), required);
        } catch (final DataNotFoundException e) {
            throw new NoSuchEntityException(e.getMessage());
        }
    }

    /**
     * Require a permission on the account of the entry: a transaction, a trade or a valuation.
     */
    public void requireEntry(final UUID entryId, final Permission required) {
        try {
            accountAccessService.requireEntry(entryId, context(), required);
        } catch (final DataNotFoundException e) {
            throw new NoSuchEntityException(e.getMessage());
        }
    }

    /**
     * Require a permission on the account of the entry, which has to be the given account.
     */
    public void requireEntry(final UUID accountId, final UUID entryId,
            final Permission required) {
        try {
            accountAccessService.requireEntry(accountId, entryId, context(), required);
        } catch (final DataNotFoundException e) {
            throw new NoSuchEntityException(e.getMessage());
        }
    }

    /**
     * Require a permission on the transfer: reading requires it on one of its accounts, changing
     * on both.
     */
    public void requireTransfer(final UUID transferId, final Permission required) {
        try {
            accountAccessService.requireTransfer(transferId, context(), required);
        } catch (final DataNotFoundException e) {
            throw new NoSuchEntityException(e.getMessage());
        }
    }
}
