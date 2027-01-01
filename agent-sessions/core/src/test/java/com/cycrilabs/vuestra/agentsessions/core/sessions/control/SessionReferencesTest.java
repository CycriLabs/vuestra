package com.cycrilabs.vuestra.agentsessions.core.sessions.control;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.acl.ext.entity.Principal;
import com.cycrilabs.vuestra.agentsessions.api.sessions.entity.AgentSessionReferencesDTO;
import com.cycrilabs.vuestra.agentsessions.core.sessions.entity.AgentSession;
import com.cycrilabs.vuestra.agentsessions.core.sessions.entity.LinkTarget;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

class SessionReferencesTest {
    private static final UUID STORED = UUID.randomUUID();
    private static final UUID NEW = UUID.randomUUID();

    @Test
    void aNewSessionNeedsReadableReferences() {
        final AgentSession session = session();

        assertThatCode(() -> SessionReferences.requireNoneNew(session, unreadable(null)))
                .doesNotThrowAnyException();
        assertThatThrownBy(() -> SessionReferences.requireNoneNew(session, unreadable("alpha")))
                .isInstanceOf(DataNotFoundException.class)
                .hasMessage("Project \"alpha\" not found.");
        assertThatThrownBy(() -> SessionReferences.requireNoneNew(session, unreadable(null, NEW)))
                .isInstanceOf(DataNotFoundException.class)
                .hasMessage("Issue \"" + NEW + "\" not found.");
    }

    @Test
    void storedReferencesMayBecomeUnreadable() {
        final AgentSession session = session();
        session.setProjectSlug("alpha");
        session.replaceUploadedLinks(List.of(LinkTarget.vuestraIssue(STORED)));

        assertThatCode(() -> SessionReferences.requireNoneNew(session,
                unreadable("alpha", STORED))).doesNotThrowAnyException();
        assertThatThrownBy(() -> SessionReferences.requireNoneNew(session,
                unreadable("beta", STORED))).hasMessage("Project \"beta\" not found.");
        assertThatThrownBy(() -> SessionReferences.requireNoneNew(session,
                unreadable("alpha", STORED, NEW))).hasMessage("Issue \"" + NEW + "\" not found.");
    }

    @Test
    void aLinkRemovedByHandIsNotNew() {
        final AgentSession session = session();
        session.replaceUploadedLinks(List.of(LinkTarget.vuestraIssue(STORED)));
        session.removeLink(LinkTarget.vuestraIssue(STORED));

        assertThatCode(() -> SessionReferences.requireNoneNew(session, unreadable(null, STORED)))
                .doesNotThrowAnyException();
    }

    private static AgentSession session() {
        return AgentSession.create(Principal.person(UUID.randomUUID()), "session-1", null);
    }

    private static AgentSessionReferencesDTO unreadable(final String projectSlug,
            final UUID... issueIds) {
        return new AgentSessionReferencesDTO(projectSlug, Set.of(issueIds));
    }
}
