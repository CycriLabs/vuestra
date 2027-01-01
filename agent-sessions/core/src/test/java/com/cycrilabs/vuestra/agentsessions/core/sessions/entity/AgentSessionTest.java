package com.cycrilabs.vuestra.agentsessions.core.sessions.entity;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

import com.cycrilabs.vuestra.acl.ext.entity.Principal;
import com.cycrilabs.vuestra.agentsessions.api.sessions.entity.AgentSessionLinkType;

/**
 * The rules for the links of a session. An empty origin stands for a link without a row.
 */
class AgentSessionTest {
    private static final LinkTarget ISSUE = LinkTarget.vuestraIssue(UUID.randomUUID());
    private static final LinkTarget OTHER = LinkTarget.vuestraIssue(UUID.randomUUID());
    private static final LinkTarget PULL_REQUEST = new LinkTarget(
            AgentSessionLinkType.GITHUB_PULL_REQUEST,
            "https://github.com/cycrilabs/vuestra/pull/1", null);

    private final AgentSession session =
            AgentSession.create(Principal.person(UUID.randomUUID()), "session-1", null);

    @ParameterizedTest
    @CsvSource({ ",UPLOAD", "UPLOAD,UPLOAD", "MANUAL,MANUAL", "REMOVED,REMOVED" })
    void anUploadWithTheLink(final AgentSessionLinkOrigin stored,
            final AgentSessionLinkOrigin expected) {
        final List<AgentSessionLink> before = store(stored);

        session.replaceUploadedLinks(List.of(ISSUE));

        assertLink(before, expected);
    }

    @ParameterizedTest
    @CsvSource({ ",", "UPLOAD,", "MANUAL,MANUAL", "REMOVED,REMOVED" })
    void anUploadWithoutTheLink(final AgentSessionLinkOrigin stored,
            final AgentSessionLinkOrigin expected) {
        final List<AgentSessionLink> before = store(stored);

        session.replaceUploadedLinks(List.of());

        assertLink(before, expected);
    }

    @ParameterizedTest
    @CsvSource({ ",MANUAL,true", "UPLOAD,MANUAL,false", "MANUAL,MANUAL,false",
            "REMOVED,MANUAL,true" })
    void addingByHand(final AgentSessionLinkOrigin stored, final AgentSessionLinkOrigin expected,
            final boolean visibleLinksChange) {
        final List<AgentSessionLink> before = store(stored);

        assertThat(session.addLink(ISSUE)).isEqualTo(visibleLinksChange);

        assertLink(before, expected);
    }

    @ParameterizedTest
    @CsvSource({ ",,false", "UPLOAD,REMOVED,true", "MANUAL,REMOVED,true",
            "REMOVED,REMOVED,false" })
    void removingByHand(final AgentSessionLinkOrigin stored,
            final AgentSessionLinkOrigin expected, final boolean visibleLinksChange) {
        final List<AgentSessionLink> before = store(stored);

        assertThat(session.removeLink(ISSUE)).isEqualTo(visibleLinksChange);

        assertLink(before, expected);
    }

    @Test
    void aRemovedLinkStaysRemovedWhenTheToolPausesSendingIt() {
        store(AgentSessionLinkOrigin.REMOVED);

        session.replaceUploadedLinks(List.of());
        session.replaceUploadedLinks(List.of(ISSUE));
        session.replaceUploadedLinks(List.of(ISSUE));

        assertThat(session.getLinks()).extracting(AgentSessionLink::getOrigin)
                .containsExactly(AgentSessionLinkOrigin.REMOVED);
    }

    @Test
    void afterRemovingAMissingLinkAnUploadCanSetIt() {
        session.removeLink(ISSUE);
        session.replaceUploadedLinks(List.of(ISSUE));

        assertThat(session.getLinks()).extracting(AgentSessionLink::getOrigin)
                .containsExactly(AgentSessionLinkOrigin.UPLOAD);
    }

    @Test
    void linksToGitHubFollowTheUploads() {
        session.replaceUploadedLinks(List.of(PULL_REQUEST));
        assertThat(session.getLinks()).extracting(AgentSessionLink::target)
                .containsExactly(PULL_REQUEST);

        session.replaceUploadedLinks(List.of());
        assertThat(session.getLinks()).isEmpty();
    }

    @ParameterizedTest
    @EnumSource(AgentSessionLinkOrigin.class)
    void otherLinksStayWhenOneIsChangedByHand(final AgentSessionLinkOrigin origin) {
        store(origin);

        session.addLink(OTHER);
        session.removeLink(OTHER);

        assertThat(session.getLinks().getFirst().target()).isEqualTo(ISSUE);
        assertThat(session.getLinks().getFirst().getOrigin()).isEqualTo(origin);
    }

    /**
     * Give the session the link with the origin; none without an origin.
     */
    private List<AgentSessionLink> store(final AgentSessionLinkOrigin origin) {
        if (origin != null) {
            session.replaceUploadedLinks(List.of(ISSUE));
            session.getLinks().getFirst().setOrigin(origin);
        }
        return List.copyOf(session.getLinks());
    }

    /**
     * The session has one row for the link with the origin, the one from before if there was one;
     * no row without an origin.
     */
    private void assertLink(final List<AgentSessionLink> before,
            final AgentSessionLinkOrigin expected) {
        if (expected == null) {
            assertThat(session.getLinks()).isEmpty();
            return;
        }
        assertThat(session.getLinks()).hasSize(1).containsAll(before);
        assertThat(session.getLinks().getFirst().target()).isEqualTo(ISSUE);
        assertThat(session.getLinks().getFirst().getOrigin()).isEqualTo(expected);
    }
}
