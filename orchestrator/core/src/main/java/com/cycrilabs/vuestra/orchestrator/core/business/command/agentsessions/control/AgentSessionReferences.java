package com.cycrilabs.vuestra.orchestrator.core.business.command.agentsessions.control;

import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.acl.ext.entity.Permission;
import com.cycrilabs.vuestra.agentsessions.api.sessions.entity.AgentSessionLinkDTO;
import com.cycrilabs.vuestra.agentsessions.api.sessions.entity.AgentSessionReferencesDTO;
import com.cycrilabs.vuestra.agentsessions.api.sessions.entity.StoreAgentSessionDTO;
import com.cycrilabs.vuestra.orchestrator.core.business.query.projects.control.ProjectAccess;
import com.cycrilabs.vuestra.service.api.exception.NoSuchEntityException;

/**
 * Finds out which of the project and the Vuestra issues a session refers to the current user may
 * not read. Whether that matters is decided when the session is stored, as a session may keep
 * references it already has.
 */
@RequiredArgsConstructor
@RequestScoped
public class AgentSessionReferences {
    private final ProjectAccess projectAccess;

    /**
     * The references that do not exist or that the current user may not read; both look the same.
     */
    public AgentSessionReferencesDTO unreadable(final StoreAgentSessionDTO session) {
        final Set<UUID> issueIds = issueIds(session);
        if (!issueIds.isEmpty()) {
            issueIds.removeAll(projectAccess.filterIssues(issueIds, Permission.READ));
        }
        return new AgentSessionReferencesDTO(
                isReadable(session.getProjectSlug()) ? null : session.getProjectSlug(), issueIds);
    }

    /**
     * Whether the user may read the project; true without a project.
     */
    private boolean isReadable(final String projectSlug) {
        if (projectSlug == null || projectSlug.isBlank()) {
            return true;
        }
        try {
            projectAccess.requireProject(projectSlug, Permission.READ);
            return true;
        } catch (final NoSuchEntityException e) {
            return false;
        }
    }

    /**
     * The Vuestra issues the session is linked to. The session is not validated yet, so links may
     * be incomplete.
     */
    static Set<UUID> issueIds(final StoreAgentSessionDTO session) {
        if (session.getLinks() == null) {
            return new LinkedHashSet<>();
        }
        return session.getLinks().stream()
                .filter(Objects::nonNull)
                .map(AgentSessionLinkDTO::getIssueId)
                .filter(Objects::nonNull)
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }
}
