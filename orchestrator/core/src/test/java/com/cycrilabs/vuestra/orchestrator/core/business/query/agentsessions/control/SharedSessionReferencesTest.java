package com.cycrilabs.vuestra.orchestrator.core.business.query.agentsessions.control;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.acl.ext.entity.Permission;
import com.cycrilabs.vuestra.agentsessions.api.sessions.entity.AgentSessionDTO;
import com.cycrilabs.vuestra.agentsessions.api.sessions.entity.AgentSessionLinkDTO;
import com.cycrilabs.vuestra.agentsessions.api.sessions.entity.AgentSessionLinkType;
import com.cycrilabs.vuestra.orchestrator.core.business.query.projects.control.ProjectAccess;

class SharedSessionReferencesTest {
    private static final UUID READABLE = UUID.randomUUID();
    private static final UUID UNREADABLE = UUID.randomUUID();
    private static final String URL = "https://github.com/cycrilabs/vuestra/pull/1";

    private final List<Collection<?>> checks = new ArrayList<>();
    private final SharedSessionReferences references =
            new SharedSessionReferences(new ProjectAccess(null, null, null) {
                @Override
                public Set<String> filterProjects(final Collection<String> slugs,
                        final Permission required) {
                    checks.add(slugs);
                    return Set.of("readable");
                }

                @Override
                public Set<UUID> filterIssues(final Collection<UUID> issueIds,
                        final Permission required) {
                    checks.add(issueIds);
                    return Set.of(READABLE);
                }
            });

    @Test
    void unreadableReferencesAreLeftOutWithOneCheckForAllSessions() {
        final AgentSessionDTO first = session(Permission.READ, "readable");
        final AgentSessionDTO second = session(Permission.WRITE, "unreadable");

        references.hideUnreadable(List.of(first, second));

        assertThat(first.getProjectSlug()).isEqualTo("readable");
        assertThat(second.getProjectSlug()).isNull();
        assertThat(List.of(first, second)).allSatisfy(session -> {
            assertThat(session.getLinks()).extracting(AgentSessionLinkDTO::getIssueId)
                    .containsExactly(null, READABLE);
            assertThat(session.getLinks().getFirst().getUrl()).isEqualTo(URL);
        });
        assertThat(checks).containsExactly(Set.of("readable", "unreadable"),
                Set.of(READABLE, UNREADABLE));
    }

    @Test
    void whoManagesTheSessionSeesAllReferences() {
        final AgentSessionDTO session = session(Permission.MANAGE, "unreadable");

        references.hideUnreadable(List.of(session));

        assertThat(session.getProjectSlug()).isEqualTo("unreadable");
        assertThat(session.getLinks()).hasSize(3);
        assertThat(checks).isEmpty();
    }

    private static AgentSessionDTO session(final Permission permission,
            final String projectSlug) {
        final AgentSessionDTO session = new AgentSessionDTO();
        session.setMyPermission(permission);
        session.setProjectSlug(projectSlug);
        session.setLinks(List.of(
                new AgentSessionLinkDTO(AgentSessionLinkType.GITHUB_PULL_REQUEST, URL, null),
                new AgentSessionLinkDTO(AgentSessionLinkType.VUESTRA_ISSUE, null, READABLE),
                new AgentSessionLinkDTO(AgentSessionLinkType.VUESTRA_ISSUE, null, UNREADABLE)));
        return session;
    }
}
