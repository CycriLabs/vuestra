package com.cycrilabs.vuestra.mcp.core.agentsessions.control;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

import jakarta.enterprise.context.ApplicationScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.agentsessions.api.sessions.entity.AgentSessionDTO;
import com.cycrilabs.vuestra.agentsessions.api.sessions.entity.AgentSessionLinkDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.query.projects.boundary.IssuesQueryService;
import com.cycrilabs.vuestra.projects.api.issues.entity.IssueDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;
import com.cycrilabs.vuestra.service.api.exception.NoSuchEntityException;

/**
 * Reads the Vuestra issues sessions are linked to, as a link only has the technical ID.
 */
@RequiredArgsConstructor
@ApplicationScoped
public class LinkedIssues {
    private final IssuesQueryService issuesQueryService;

    /**
     * Reads each linked issue once, also if several sessions are linked to it.
     *
     * @return the issues by ID, without those that no longer exist or the user may not read
     */
    public Map<UUID, IssueDTO> read(final Collection<AgentSessionDTO> sessions) {
        final List<UUID> ids = sessions.stream()
                .flatMap(session -> session.getLinks().stream())
                .map(AgentSessionLinkDTO::getIssueId)
                .filter(Objects::nonNull)
                .distinct()
                .toList();
        final Map<UUID, IssueDTO> issues = new HashMap<>();
        for (final UUID id : ids) {
            try {
                issues.put(id, issuesQueryService.read(id));
            } catch (final DataNotFoundException | NoSuchEntityException e) {
                // left out: users that manage a session also get its links to such issues
            }
        }
        return issues;
    }
}
