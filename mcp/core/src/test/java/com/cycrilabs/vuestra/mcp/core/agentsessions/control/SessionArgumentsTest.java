package com.cycrilabs.vuestra.mcp.core.agentsessions.control;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.UUID;

import org.junit.jupiter.api.Test;

import io.quarkiverse.mcp.server.ToolCallException;

class SessionArgumentsTest {
    private static final String PULL_REQUEST = "https://github.com/owner/repository/pull/1";

    @Test
    void acceptsOneLinkOrNone() {
        assertThatCode(() -> {
            SessionArguments.checkLink(null, null, null);
            SessionArguments.checkLink(" ", "", " ");
            SessionArguments.checkLink(PULL_REQUEST, null, null);
            SessionArguments.checkLink(null, "web", "WEB-12");
        }).doesNotThrowAnyException();
    }

    @Test
    void rejectsAnIssueWithoutItsProject() {
        assertThatThrownBy(() -> SessionArguments.checkLink(null, " ", "WEB-12"))
                .isInstanceOf(ToolCallException.class)
                .hasMessageContaining("needs its project");
    }

    @Test
    void rejectsAProjectWithoutIssue() {
        assertThatThrownBy(() -> SessionArguments.checkLink(null, "web", null))
                .isInstanceOf(ToolCallException.class)
                .hasMessageContaining("cannot be filtered by project alone");
        assertThatThrownBy(() -> SessionArguments.checkLink(PULL_REQUEST, "web", null))
                .isInstanceOf(ToolCallException.class);
    }

    @Test
    void rejectsALinkTogetherWithAnIssue() {
        assertThatThrownBy(() -> SessionArguments.checkLink(PULL_REQUEST, "web", "WEB-12"))
                .isInstanceOf(ToolCallException.class)
                .hasMessage("Pass either link or project and issue, not both.");
    }

    @Test
    void readsTheIdOfASession() {
        final UUID id = UUID.randomUUID();

        assertThat(SessionArguments.sessionId(" " + id + " ")).isEqualTo(id);
    }

    @Test
    void rejectsOtherIds() {
        assertThatThrownBy(() -> SessionArguments.sessionId("WEB-12"))
                .isInstanceOf(ToolCallException.class)
                .hasMessage("Invalid session 'WEB-12': use the id of a session from "
                        + "search_agent_sessions.");
        assertThatThrownBy(() -> SessionArguments.sessionId(" "))
                .isInstanceOf(ToolCallException.class);
    }
}
