package com.cycrilabs.vuestra.agentsessions.api.access.boundary;

import java.util.UUID;

import jakarta.validation.constraints.NotNull;

import com.cycrilabs.vuestra.acl.ext.context.AccessContext;
import com.cycrilabs.vuestra.acl.ext.entity.Permission;
import com.cycrilabs.vuestra.service.api.exception.AccessDeniedException;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

/**
 * Checks the access to agent sessions.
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
}
