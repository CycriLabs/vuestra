package com.cycrilabs.vuestra.orchestrator.core.business.command.agentsessions.control;

import java.text.MessageFormat;
import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.acl.ext.entity.Permission;
import com.cycrilabs.vuestra.agentsessions.api.sessions.entity.AgentSessionLinkDTO;
import com.cycrilabs.vuestra.agentsessions.api.sessions.entity.StoreAgentSessionDTO;
import com.cycrilabs.vuestra.orchestrator.core.business.query.projects.control.ProjectAccess;
import com.cycrilabs.vuestra.service.api.exception.NoSuchEntityException;

/**
 * Checks that the current user may read the project and the Vuestra issues a session refers to.
 */
@RequiredArgsConstructor
@RequestScoped
public class AgentSessionReferences {
    private final ProjectAccess projectAccess;

    /**
     * @throws NoSuchEntityException
     *         if the project or an issue does not exist or the user may not read it; both give the
     *         same answer
     */
    public void requireReadable(final StoreAgentSessionDTO session) {
        if (session.getProjectSlug() != null) {
            projectAccess.requireProject(session.getProjectSlug(), Permission.READ);
        }
        final Set<UUID> issueIds = issueIds(session);
        if (!issueIds.isEmpty()) {
            requireAll(issueIds, projectAccess.filterIssues(issueIds, Permission.READ));
        }
    }

    /**
     * The Vuestra issues the session is linked to. The session is not validated yet, so links may
     * be incomplete.
     */
    static Set<UUID> issueIds(final StoreAgentSessionDTO session) {
        if (session.getLinks() == null) {
            return Set.of();
        }
        return session.getLinks().stream()
                .filter(Objects::nonNull)
                .map(AgentSessionLinkDTO::getIssueId)
                .filter(Objects::nonNull)
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }

    static void requireAll(final Set<UUID> issueIds, final Set<UUID> readable) {
        for (final UUID issueId : issueIds) {
            if (!readable.contains(issueId)) {
                throw new NoSuchEntityException(
                        MessageFormat.format("Issue \"{0}\" not found.", issueId));
            }
        }
    }
}
