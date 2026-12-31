package com.cycrilabs.vuestra.agentsessions.core.access.control;

import java.text.MessageFormat;
import java.util.Optional;
import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;
import jakarta.transaction.Transactional;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.acl.ext.context.AccessContext;
import com.cycrilabs.vuestra.acl.ext.control.AccessEvaluator;
import com.cycrilabs.vuestra.acl.ext.control.AccessGuard;
import com.cycrilabs.vuestra.acl.ext.control.AclEntries;
import com.cycrilabs.vuestra.acl.ext.control.OwnershipTransfer;
import com.cycrilabs.vuestra.acl.ext.dto.AccessDTO;
import com.cycrilabs.vuestra.acl.ext.dto.GrantDTO;
import com.cycrilabs.vuestra.acl.ext.dto.TransferOwnershipDTO;
import com.cycrilabs.vuestra.acl.ext.dto.UpdateAccessDTO;
import com.cycrilabs.vuestra.acl.ext.entity.Grant;
import com.cycrilabs.vuestra.acl.ext.entity.Ownership;
import com.cycrilabs.vuestra.acl.ext.entity.Permission;
import com.cycrilabs.vuestra.acl.ext.entity.Principal;
import com.cycrilabs.vuestra.agentsessions.api.access.boundary.AgentSessionAccessService;
import com.cycrilabs.vuestra.agentsessions.core.sessions.boundary.AgentSessionsRepository;
import com.cycrilabs.vuestra.agentsessions.core.sessions.entity.AgentSession;
import com.cycrilabs.vuestra.service.api.exception.AccessDeniedException;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;
import com.cycrilabs.vuestra.service.api.exception.DuplicateEntityKeyException;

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

    @Override
    public AccessDTO readAccess(final UUID id, final AccessContext context)
            throws DataNotFoundException {
        return toDTO(requireManaged(repository.findById(id), context), context);
    }

    @Override
    public AccessDTO updateAccess(final UUID id, final UpdateAccessDTO access,
            final AccessContext context) throws DataNotFoundException {
        final AgentSession session = requireManaged(repository.findByIdForUpdate(id), context);
        AclEntries.replace(session.getAclEntries(),
                access.getEntries().stream().map(GrantDTO::toGrant).toList(), context,
                session::addAclEntry);
        session.setVisibility(access.getVisibility());
        return toDTO(session, context);
    }

    @Override
    public AccessDTO transferOwnership(final UUID id, final TransferOwnershipDTO transfer,
            final AccessContext context)
            throws DataNotFoundException, DuplicateEntityKeyException {
        final Principal target = transfer.toPrincipal();
        // keeps the new owner from uploading a session with this external ID at the same time
        repository.lock(target, repository.findExternalId(id));
        final AgentSession session = requireManaged(repository.findByIdForUpdate(id), context);
        final Principal owner = session.getOwnership().owner();
        final Optional<Grant> kept =
                OwnershipTransfer.transfer(owner, Permission.MANAGE, target, context);
        if (!target.equals(owner)) {
            if (repository.exists(target, session.getExternalId())) {
                throw new DuplicateEntityKeyException(MessageFormat.format(
                        "The new owner already has a session with the external ID \"{0}\".",
                        session.getExternalId()));
            }
            kept.ifPresent(grant -> AclEntries.put(session.getAclEntries(), grant,
                    session::addAclEntry));
            session.setOwnership(new Ownership(target));
        }
        return toDTO(session, context);
    }

    private static AgentSession requireManaged(final AgentSession session,
            final AccessContext context) throws DataNotFoundException {
        AccessGuard.require(session, session.getAclEntries(), context, Permission.MANAGE,
                AgentSession.NAME, session.getId());
        return session;
    }

    private static AccessDTO toDTO(final AgentSession session, final AccessContext context) {
        return AccessDTO.of(session, session.getAclEntries(),
                AccessEvaluator.effective(session, session.getAclEntries(), context)
                        .orElse(null));
    }
}
