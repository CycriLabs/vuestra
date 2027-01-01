package com.cycrilabs.vuestra.mcp.core.agentsessions.control;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

import jakarta.enterprise.context.ApplicationScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.agentsessions.api.sessions.entity.AgentSessionDTO;
import com.cycrilabs.vuestra.agentsessions.api.sessions.entity.AgentSessionLinkDTO;
import com.cycrilabs.vuestra.agentsessions.api.sessions.entity.TokenUsageDTO;
import com.cycrilabs.vuestra.mcp.core.agentsessions.entity.AgentSessionSummaryView;
import com.cycrilabs.vuestra.mcp.core.agentsessions.entity.AgentSessionView;
import com.cycrilabs.vuestra.mcp.core.agentsessions.entity.SessionLinkView;
import com.cycrilabs.vuestra.mcp.core.infrastructure.UiLinks;
import com.cycrilabs.vuestra.projects.api.issues.entity.IssueDTO;

/**
 * Maps sessions to the views the session tools return.
 */
@RequiredArgsConstructor
@ApplicationScoped
public class AgentSessionViews {
    private final UiLinks uiLinks;

    /**
     * @param issues the linked Vuestra issues by ID; links to other issues are left out
     */
    public AgentSessionSummaryView summary(final AgentSessionDTO session,
            final Map<UUID, IssueDTO> issues) {
        return new AgentSessionSummaryView(session.getId(), session.getTitle(),
                session.getAgentRole(), name(session.getStatus()), session.getProjectSlug(),
                session.getRepository(), session.getBranch(), session.getStartTime(),
                session.getEndTime(), links(session, issues), session.getHandoffSummary() != null,
                uiLinks.agentSession(session.getId()));
    }

    /**
     * @param issues the linked Vuestra issues by ID; links to other issues are left out
     */
    public AgentSessionView details(final AgentSessionDTO session,
            final Map<UUID, IssueDTO> issues) {
        return new AgentSessionView(session.getId(), session.getTitle(), session.getAgentRole(),
                name(session.getStatus()), session.getProjectSlug(), session.getRepository(),
                session.getBranch(), session.getStartTime(), session.getEndTime(),
                session.getTool(), session.getToolVersion(), session.getModel(),
                tokenUsage(session.getTokenUsage()), session.getParentId(),
                links(session, issues), session.getHandoffSummary(),
                uiLinks.agentSession(session.getId()));
    }

    private List<SessionLinkView> links(final AgentSessionDTO session,
            final Map<UUID, IssueDTO> issues) {
        return session.getLinks().stream()
                .map(link -> link(link, issues))
                .filter(Objects::nonNull)
                .toList();
    }

    private SessionLinkView link(final AgentSessionLinkDTO link,
            final Map<UUID, IssueDTO> issues) {
        if (link.getIssueId() == null) {
            return new SessionLinkView(name(link.getType()), null, null, null, link.getUrl());
        }
        final IssueDTO issue = issues.get(link.getIssueId());
        if (issue == null) {
            return null;
        }
        final String project = issue.getProject() == null ? null : issue.getProject().getSlug();
        return new SessionLinkView(name(link.getType()), project, issue.getBusinessId(),
                issue.getTitle(), uiLinks.issue(project, issue.getBusinessId()));
    }

    private static AgentSessionView.TokenUsage tokenUsage(final TokenUsageDTO usage) {
        return usage == null ? null
                             : new AgentSessionView.TokenUsage(usage.getInput(), usage.getOutput(),
                                     usage.getCacheRead(), usage.getCacheWrite());
    }

    private static String name(final Enum<?> value) {
        return value == null ? null : value.name();
    }
}
