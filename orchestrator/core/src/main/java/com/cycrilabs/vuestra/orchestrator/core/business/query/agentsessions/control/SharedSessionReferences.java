package com.cycrilabs.vuestra.orchestrator.core.business.query.agentsessions.control;

import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.acl.ext.entity.Permission;
import com.cycrilabs.vuestra.agentsessions.api.sessions.entity.AgentSessionDTO;
import com.cycrilabs.vuestra.agentsessions.api.sessions.entity.AgentSessionLinkDTO;
import com.cycrilabs.vuestra.orchestrator.core.business.query.projects.control.ProjectAccess;

/**
 * Leaves out the project and the Vuestra issues of a shared session that the current user may not
 * read, so that sharing a session reveals nothing about them. Users that may manage the session see
 * all its references; URLs of GitHub are visible to every reader.
 */
@RequiredArgsConstructor
@RequestScoped
public class SharedSessionReferences {
    private final ProjectAccess projectAccess;

    /**
     * Remove the references the user may not know from the sessions, with one check for all of them.
     */
    public void hideUnreadable(final Collection<AgentSessionDTO> sessions) {
        final List<AgentSessionDTO> shared = sessions.stream()
                .filter(session -> session.getMyPermission() != Permission.MANAGE)
                .toList();
        final Set<String> projectSlugs = shared.stream()
                .map(AgentSessionDTO::getProjectSlug)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        final Set<UUID> issueIds = shared.stream()
                .flatMap(session -> session.getLinks().stream())
                .map(AgentSessionLinkDTO::getIssueId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        hide(shared,
                projectSlugs.isEmpty()
                ? Set.of()
                : projectAccess.filterProjects(projectSlugs, Permission.READ),
                issueIds.isEmpty()
                ? Set.of()
                : projectAccess.filterIssues(issueIds, Permission.READ));
    }

    /**
     * Whether the user may read the issue.
     */
    public boolean isReadable(final UUID issueId) {
        return projectAccess.filterIssues(Set.of(issueId), Permission.READ).contains(issueId);
    }

    static void hide(final Collection<AgentSessionDTO> shared, final Set<String> readableProjects,
            final Set<UUID> readableIssues) {
        for (final AgentSessionDTO session : shared) {
            if (session.getProjectSlug() != null
                    && !readableProjects.contains(session.getProjectSlug())) {
                session.setProjectSlug(null);
            }
            session.setLinks(session.getLinks().stream()
                    .filter(link -> link.getIssueId() == null
                            || readableIssues.contains(link.getIssueId()))
                    .toList());
        }
    }
}
