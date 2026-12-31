package com.cycrilabs.vuestra.agentsessions.api.access.boundary;

import java.util.UUID;

import jakarta.validation.constraints.NotNull;

import com.cycrilabs.vuestra.acl.ext.context.AccessContext;
import com.cycrilabs.vuestra.acl.ext.dto.AccessDTO;
import com.cycrilabs.vuestra.acl.ext.dto.TransferOwnershipDTO;
import com.cycrilabs.vuestra.acl.ext.dto.UpdateAccessDTO;
import com.cycrilabs.vuestra.acl.ext.entity.Permission;
import com.cycrilabs.vuestra.service.api.exception.AccessDeniedException;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;
import com.cycrilabs.vuestra.service.api.exception.DuplicateEntityKeyException;

/**
 * Checks and changes the access to agent sessions.
 */
public interface AgentSessionAccessService {
    /**
     * Require a permission on the session.
     *
     * @return the effective permission
     * @throws DataNotFoundException
     *         if the session does not exist or the user may not even read it
     * @throws AccessDeniedException
     *         if the user may read the session but lacks the required permission
     */
    @NotNull
    Permission requireSession(@NotNull UUID id, @NotNull AccessContext context,
            @NotNull Permission required) throws DataNotFoundException;

    /**
     * Owner, visibility and entries of the session, without the names of the principals. Requires
     * {@link Permission#MANAGE}, as the entries tell who else uses the session.
     */
    @NotNull
    AccessDTO readAccess(@NotNull UUID id, @NotNull AccessContext context)
            throws DataNotFoundException;

    /**
     * Replace visibility and entries of the session; requires {@link Permission#MANAGE}. The
     * caller checks that added persons exist.
     *
     * @return the saved access; without permission if the user removed their own access
     * @throws com.cycrilabs.vuestra.acl.ext.control.InvalidAccessException
     *         if a principal is contained twice
     * @throws DataNotFoundException
     *         if the session is not accessible, or an organization is added that the person is not
     *         employed by
     */
    @NotNull
    AccessDTO updateAccess(@NotNull UUID id, @NotNull UpdateAccessDTO access,
            @NotNull AccessContext context) throws DataNotFoundException;

    /**
     * Transfer the ownership of the session; requires {@link Permission#MANAGE}, which a
     * person as previous owner keeps as an entry; if an organization was the owner, the current
     * person keeps it instead. The caller checks that a person as new owner exists.
     *
     * @return the saved access
     * @throws DataNotFoundException
     *         if the session is not accessible, or the person is not employed by the organization
     *         that should become the owner
     * @throws DuplicateEntityKeyException
     *         if the new owner already has a session with the same external ID; nothing is changed
     */
    @NotNull
    AccessDTO transferOwnership(@NotNull UUID id, @NotNull TransferOwnershipDTO transfer,
            @NotNull AccessContext context)
            throws DataNotFoundException, DuplicateEntityKeyException;
}
