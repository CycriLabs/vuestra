package com.cycrilabs.vuestra.orchestrator.core.business.query.agentsessions.control;

import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.acl.ext.context.AccessContext;
import com.cycrilabs.vuestra.acl.ext.entity.Permission;
import com.cycrilabs.vuestra.agentsessions.api.access.boundary.AgentSessionAccessService;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.access.CurrentAccessContext;
import com.cycrilabs.vuestra.service.api.exception.AccessDeniedException;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;
import com.cycrilabs.vuestra.service.api.exception.NoSuchEntityException;

/**
 * Checks the access of the current request to agent sessions, before queries and before processes
 * start; process tasks then work without checks. Users that may not read the session get a
 * {@link NoSuchEntityException} (404), users that may read it but lack the required permission an
 * {@link AccessDeniedException} (403).
 */
@RequiredArgsConstructor
@RequestScoped
public class AgentSessionAccess {
    private final AgentSessionAccessService accessService;
    private final CurrentAccessContext currentAccessContext;

    /**
     * The access context of the current request.
     */
    public AccessContext context() {
        return currentAccessContext.get();
    }

    /**
     * Require a permission on the session.
     *
     * @return the effective permission
     */
    public Permission requireSession(final UUID id, final Permission required) {
        try {
            return accessService.requireSession(id, context(), required);
        } catch (final DataNotFoundException e) {
            throw new NoSuchEntityException(e.getMessage());
        }
    }
}
