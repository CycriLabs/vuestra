package com.cycrilabs.vuestra.agentsessions.core.sessions.control;

import static com.cycrilabs.vuestra.agentsessions.core.sessions.control.Sessions.completed;
import static com.cycrilabs.vuestra.agentsessions.core.sessions.control.Sessions.pullRequest;
import static com.cycrilabs.vuestra.agentsessions.core.sessions.control.Sessions.vuestraIssue;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import com.cycrilabs.vuestra.acl.ext.context.AccessContext;
import com.cycrilabs.vuestra.acl.ext.entity.Grant;
import com.cycrilabs.vuestra.acl.ext.entity.Permission;
import com.cycrilabs.vuestra.acl.ext.entity.Principal;
import com.cycrilabs.vuestra.agentsessions.core.sessions.entity.AgentSession;
import com.cycrilabs.vuestra.agentsessions.core.sessions.entity.AgentSessionLink;
import com.cycrilabs.vuestra.service.api.exception.AccessDeniedException;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

class IssueLinksTest {
    private static final UUID LINKED = UUID.randomUUID();
    private static final UUID OTHER = UUID.randomUUID();
    private static final UUID NEW = UUID.randomUUID();
    private static final Instant BEFORE = Instant.parse("2026-12-30T10:00:00Z");

    private final AccessContext reader = person();
    private final AccessContext writer = person();
    private final AccessContext manager = person();
    private final AccessContext stranger = person();
    private AgentSession session;
    private List<AgentSessionLink> before;

    @BeforeEach
    void createSession() {
        session = AgentSession.create(Principal.organization(UUID.randomUUID()), "session-1",
                null);
        session.setId(UUID.randomUUID());
        AgentSessionsServiceImpl.replace(session, completed(
                pullRequest("https://github.com/cycrilabs/vuestra/pull/1"),
                vuestraIssue(LINKED), vuestraIssue(OTHER)), new AgentSessionMapperImpl());
        session.setUpdated(BEFORE);
        grant(reader, Permission.READ);
        grant(writer, Permission.WRITE);
        grant(manager, Permission.MANAGE);
        before = List.copyOf(session.getLinks());
    }

    @Test
    void linkingAddsOnlyThisLink() throws DataNotFoundException {
        IssueLinks.link(session, NEW, true, writer);

        assertThat(session.getLinks()).hasSize(4).containsAll(before);
        assertThat(session.getLinks().getLast().getIssueId()).isEqualTo(NEW);
        assertThat(session.getLinks().getLast().getSession()).isSameAs(session);
        assertThat(session.getTitle()).isEqualTo(completed().getTitle());
        assertThat(session.getUpdated()).isAfter(BEFORE);
    }

    @Test
    void unlinkingRemovesOnlyThisLink() throws DataNotFoundException {
        IssueLinks.unlink(session, LINKED, true, writer);

        assertThat(visibleLinks()).containsExactly(before.get(0), before.get(2));
        assertThat(session.getTitle()).isEqualTo(completed().getTitle());
        assertThat(session.getUpdated()).isAfter(BEFORE);
    }

    @Test
    void theUpdateTimeStaysIfTheVisibleLinksDo() throws DataNotFoundException {
        IssueLinks.link(session, LINKED, true, writer);
        IssueLinks.link(session, LINKED, true, writer);
        IssueLinks.unlink(session, NEW, true, writer);
        assertUnchanged();

        IssueLinks.unlink(session, LINKED, true, writer);
        session.setUpdated(BEFORE);
        IssueLinks.unlink(session, LINKED, true, writer);
        assertThat(session.getUpdated()).isEqualTo(BEFORE);
    }

    @Test
    void linkingARemovedIssueShowsItAgain() throws DataNotFoundException {
        IssueLinks.unlink(session, LINKED, true, writer);
        session.setUpdated(BEFORE);

        IssueLinks.link(session, LINKED, true, writer);

        assertThat(visibleLinks()).containsExactlyElementsOf(before);
        assertThat(session.getUpdated()).isAfter(BEFORE);
    }

    @ParameterizedTest
    @ValueSource(booleans = { true, false })
    void readingTheSessionIsNotEnough(final boolean issueReadable) {
        assertThatThrownBy(() -> IssueLinks.link(session, NEW, issueReadable, reader))
                .isInstanceOf(AccessDeniedException.class);
        assertThatThrownBy(() -> IssueLinks.unlink(session, LINKED, issueReadable, reader))
                .isInstanceOf(AccessDeniedException.class);
        assertUnchanged();
    }

    @ParameterizedTest
    @ValueSource(booleans = { true, false })
    void withoutAccessTheSessionIsNotFound(final boolean issueReadable) {
        final String message = "Agent session \"" + session.getId() + "\" not found.";

        assertThatThrownBy(() -> IssueLinks.link(session, NEW, issueReadable, stranger))
                .isInstanceOf(DataNotFoundException.class).hasMessage(message);
        assertThatThrownBy(() -> IssueLinks.unlink(session, LINKED, issueReadable, stranger))
                .isInstanceOf(DataNotFoundException.class).hasMessage(message);
        assertUnchanged();
    }

    @Test
    void anUnreadableIssueCannotBeLinkedEvenIfTheLinkExists() {
        for (final AccessContext context : List.of(writer, manager)) {
            for (final UUID issueId : List.of(NEW, LINKED)) {
                assertThatThrownBy(() -> IssueLinks.link(session, issueId, false, context))
                        .isInstanceOf(DataNotFoundException.class)
                        .hasMessage("Issue \"" + issueId + "\" not found.");
            }
        }
        assertUnchanged();
    }

    @Test
    void unlinkingAnUnreadableIssueDoesNotTellWhetherTheLinkExists() {
        for (final UUID issueId : List.of(NEW, LINKED)) {
            assertThatThrownBy(() -> IssueLinks.unlink(session, issueId, false, writer))
                    .isInstanceOf(DataNotFoundException.class)
                    .hasMessage("Issue \"" + issueId + "\" not found.");
        }
        assertUnchanged();
    }

    @Test
    void managersCanRemoveLinksToUnreadableIssues() throws DataNotFoundException {
        IssueLinks.unlink(session, NEW, false, manager);
        assertUnchanged();

        IssueLinks.unlink(session, LINKED, false, manager);
        assertThat(visibleLinks()).containsExactly(before.get(0), before.get(2));
    }

    private List<AgentSessionLink> visibleLinks() {
        return session.getLinks().stream()
                .filter(link -> link.getOrigin().isVisible())
                .toList();
    }

    private void assertUnchanged() {
        assertThat(session.getLinks()).containsExactlyElementsOf(before);
        assertThat(session.getUpdated()).isEqualTo(BEFORE);
    }

    private void grant(final AccessContext context, final Permission permission) {
        session.addAclEntry(new Grant(Principal.person(context.requirePersonId()), permission));
    }

    private static AccessContext person() {
        return AccessContext.of(UUID.randomUUID(), List.of());
    }
}
