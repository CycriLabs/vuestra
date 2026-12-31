package com.cycrilabs.vuestra.accounting.api.access.boundary;

import java.util.UUID;

import com.cycrilabs.vuestra.acl.ext.context.AccessContext;
import com.cycrilabs.vuestra.acl.ext.dto.AccessDTO;
import com.cycrilabs.vuestra.acl.ext.dto.TransferOwnershipDTO;
import com.cycrilabs.vuestra.acl.ext.dto.UpdateAccessDTO;
import com.cycrilabs.vuestra.acl.ext.entity.Permission;
import com.cycrilabs.vuestra.service.api.exception.AccessDeniedException;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

/**
 * Checks the access to accounts and to the data of accounts. Balances, entries (transactions,
 * trades and valuations) with their tags, and transfers have no access control of their own:
 * reading them requires {@link Permission#READ} on their account, changing them
 * {@link Permission#WRITE}.
 * <p>
 * Each method throws a {@link DataNotFoundException} if the user may not even read the account,
 * and an {@link AccessDeniedException} if the user may read it but lacks the required permission.
 */
public interface AccountAccessService {
    /**
     * Require a permission on the account.
     *
     * @return the effective permission
     */
    Permission requireAccount(UUID accountId, AccessContext context, Permission required)
            throws DataNotFoundException;

    /**
     * Require a permission on the account of the entry, i.e. of a transaction, a trade or a
     * valuation.
     *
     * @return the effective permission
     */
    Permission requireEntry(UUID entryId, AccessContext context, Permission required)
            throws DataNotFoundException;

    /**
     * Require a permission on the account of the entry, which has to be the given account.
     *
     * @return the effective permission
     */
    Permission requireEntry(UUID accountId, UUID entryId, AccessContext context,
            Permission required) throws DataNotFoundException;

    /**
     * Require a permission on the transfer. It can be read by everybody who may read one of its
     * two accounts; changing it requires the permission on both.
     *
     * @return the effective permission
     */
    Permission requireTransfer(UUID transferId, AccessContext context, Permission required)
            throws DataNotFoundException;

    /**
     * Owner, visibility and entries of the account, without the names of the principals. Requires
     * {@link Permission#MANAGE}, as the entries tell who else uses the account.
     */
    AccessDTO readAccess(UUID accountId, AccessContext context) throws DataNotFoundException;

    /**
     * Replace visibility and entries of the account; requires {@link Permission#MANAGE}. The
     * caller checks that added persons exist.
     *
     * @return the saved access; without permission if the user removed their own access
     * @throws com.cycrilabs.vuestra.acl.ext.control.InvalidAccessException
     *         if a principal is contained twice
     * @throws DataNotFoundException
     *         if the account is not accessible, or an organization is added that the person is not
     *         employed by
     */
    AccessDTO updateAccess(UUID accountId, UpdateAccessDTO access, AccessContext context)
            throws DataNotFoundException;

    /**
     * Transfer the ownership of the account; requires {@link Permission#MANAGE}, which a
     * person as previous owner keeps as an entry; if an organization was the owner, the current
     * person keeps it instead. The caller checks that a person as new owner exists.
     *
     * @return the saved access
     * @throws DataNotFoundException
     *         if the account is not accessible, or the person is not employed by the organization
     *         that should become the owner
     */
    AccessDTO transferOwnership(UUID accountId, TransferOwnershipDTO transfer,
            AccessContext context) throws DataNotFoundException;
}
