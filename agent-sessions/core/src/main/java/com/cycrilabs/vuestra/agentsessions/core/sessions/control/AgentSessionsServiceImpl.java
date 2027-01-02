package com.cycrilabs.vuestra.agentsessions.core.sessions.control;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;
import jakarta.transaction.Transactional;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.acl.ext.context.AccessContext;
import com.cycrilabs.vuestra.acl.ext.control.AccessEvaluator;
import com.cycrilabs.vuestra.acl.ext.control.AccessGuard;
import com.cycrilabs.vuestra.acl.ext.entity.Permission;
import com.cycrilabs.vuestra.acl.ext.entity.Principal;
import com.cycrilabs.vuestra.agentsessions.api.sessions.boundary.AgentSessionsService;
import com.cycrilabs.vuestra.agentsessions.api.sessions.entity.AgentSessionDTO;
import com.cycrilabs.vuestra.agentsessions.api.sessions.entity.AgentSessionReferencesDTO;
import com.cycrilabs.vuestra.agentsessions.api.sessions.entity.AgentSessionStatisticsDTO;
import com.cycrilabs.vuestra.agentsessions.api.sessions.entity.AgentSessionStatisticsRequestDTO;
import com.cycrilabs.vuestra.agentsessions.api.sessions.entity.AgentSessionsRequestDTO;
import com.cycrilabs.vuestra.agentsessions.api.sessions.entity.InvalidAgentSessionException;
import com.cycrilabs.vuestra.agentsessions.api.sessions.entity.StoreAgentSessionDTO;
import com.cycrilabs.vuestra.agentsessions.core.sessions.boundary.AgentSessionsRepository;
import com.cycrilabs.vuestra.agentsessions.core.sessions.entity.AgentSession;
import com.cycrilabs.vuestra.agentsessions.core.sessions.entity.LinkTarget;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.AccessDeniedException;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@Transactional(dontRollbackOn = { DataNotFoundException.class, AccessDeniedException.class,
        InvalidAgentSessionException.class })
@RequestScoped
public class AgentSessionsServiceImpl implements AgentSessionsService {
    private static final int TOP_SESSIONS = 10;

    private final AgentSessionsRepository repository;
    private final AgentSessionMapper mapper;

    @Override
    public void validate(final StoreAgentSessionDTO session) {
        AgentSessionValidator.validate(session);
    }

    @Override
    public AgentSessionDTO store(final StoreAgentSessionDTO session, final UUID ownerId,
            final String creator, final AgentSessionReferencesDTO unreadable)
            throws DataNotFoundException {
        AgentSessionValidator.validate(session);
        final Principal owner = Principal.person(ownerId);
        // before the lookup, so that of two simultaneous uploads the second one finds the session
        repository.lock(owner, session.getExternalId());
        final AgentSession entity = repository.findForUpdate(owner, session.getExternalId())
                .orElseGet(() -> AgentSession.create(owner, session.getExternalId(), creator));
        // under the lock, so that the references are those the upload replaces
        SessionReferences.requireNoneNew(entity, unreadable);
        replace(entity, session, mapper);
        repository.persist(entity);
        return toDTO(entity, AccessContext.system());
    }

    @Override
    public ListDTO<AgentSessionDTO> read(final AgentSessionsRequestDTO requestParams,
            final AccessContext context) {
        AgentSessionValidator.validateSort(requestParams);
        final LinkTarget link = AgentSessionValidator.linkFilter(requestParams).orElse(null);
        final List<AgentSessionDTO> sessions =
                repository.findByFilter(requestParams, link, context).stream()
                        .map(session -> toDTO(session, context))
                        .toList();
        return new ListDTO<>(sessions, repository.countByFilter(requestParams, link, context));
    }

    @Override
    public AgentSessionStatisticsDTO readStatistics(
            final AgentSessionStatisticsRequestDTO request, final AccessContext context) {
        final StatisticsPeriod period = AgentSessionValidator.statisticsPeriod(request);
        final LinkTarget link = AgentSessionValidator.linkFilter(request).orElse(null);
        return AgentSessionStatistics.of(period,
                repository.findTokensByFilter(request, link, context),
                repository.findTopByTokens(request, link, context, TOP_SESSIONS));
    }

    @Override
    public AgentSessionDTO read(final UUID id, final AccessContext context)
            throws DataNotFoundException {
        final AgentSession session = repository.findById(id);
        AccessGuard.require(session, session.getAclEntries(), context, Permission.READ,
                AgentSession.NAME, id);
        final AgentSessionDTO dto = toDTO(session, context);
        dto.setParentId(repository.findParent(session)
                .filter(parent -> isReadable(parent, context))
                .map(AgentSession::getId)
                .orElse(null));
        return dto;
    }

    @Override
    public void linkIssue(final UUID id, final UUID issueId, final boolean issueReadable,
            final AccessContext context) throws DataNotFoundException {
        IssueLinks.link(repository.findByIdForUpdate(id), issueId, issueReadable, context);
    }

    @Override
    public void unlinkIssue(final UUID id, final UUID issueId, final boolean issueReadable,
            final AccessContext context) throws DataNotFoundException {
        IssueLinks.unlink(repository.findByIdForUpdate(id), issueId, issueReadable, context);
    }

    @Override
    public void delete(final UUID id) throws DataNotFoundException {
        repository.delete(id);
    }

    /**
     * Replace the metadata and the uploaded links of the session; links changed by hand, owner,
     * visibility and ACL entries stay.
     */
    static void replace(final AgentSession entity, final StoreAgentSessionDTO session,
            final AgentSessionMapper mapper) {
        mapper.replaceMetadata(session, entity);
        entity.replaceUploadedLinks(AgentSessionValidator.targets(session));
        // also if only links changed
        entity.setUpdated(Instant.now());
    }

    static boolean isReadable(final AgentSession session, final AccessContext context) {
        return AccessEvaluator.effective(session, session.getAclEntries(), context).isPresent();
    }

    private AgentSessionDTO toDTO(final AgentSession session, final AccessContext context) {
        final AgentSessionDTO dto = mapper.toDTO(session);
        dto.setMyPermission(AccessEvaluator.effective(session, session.getAclEntries(), context)
                .orElse(null));
        return dto;
    }
}
