package com.cycrilabs.vuestra.agentsessions.core.access.control;

import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;
import jakarta.transaction.Transactional;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.acl.ext.context.AccessContext;
import com.cycrilabs.vuestra.acl.ext.control.AccessGuard;
import com.cycrilabs.vuestra.acl.ext.entity.Permission;
import com.cycrilabs.vuestra.agentsessions.api.access.boundary.AgentSessionAccessService;
import com.cycrilabs.vuestra.agentsessions.core.sessions.boundary.AgentSessionsRepository;
import com.cycrilabs.vuestra.agentsessions.core.sessions.entity.AgentSession;
import com.cycrilabs.vuestra.service.api.exception.AccessDeniedException;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@Transactional(dontRollbackOn = { DataNotFoundException.class, AccessDeniedException.class })
@RequestScoped
public class AgentSessionAccessServiceImpl implements AgentSessionAccessService {
    private final AgentSessionsRepository repository;

    @Override
    public Permission requireSession(final UUID id, final AccessContext context,
            final Permission required) throws DataNotFoundException {
        final AgentSession session = repository.findById(id);
        return AccessGuard.require(session, session.getAclEntries(), context, required,
                AgentSession.NAME, id);
    }
}
