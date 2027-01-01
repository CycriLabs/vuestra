package com.cycrilabs.vuestra.mcp.core.infrastructure;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;

class UiLinksTest {
    @Test
    void linksProjectsAndIssues() {
        final UiLinks links = new UiLinks(Optional.of("https://vuestra.example.com/"));

        assertThat(links.project("my project")).isEqualTo(
                "https://vuestra.example.com/projects/my%20project");
        assertThat(links.issue("vuestra", "VUE-12")).isEqualTo(
                "https://vuestra.example.com/projects/vuestra/issues/VUE-12");
    }

    @Test
    void linksAgentSessions() {
        final UUID id = UUID.fromString("7d1f6c1e-3a54-4c0e-9a57-0c8a4f1f2b11");

        assertThat(new UiLinks(Optional.of("https://vuestra.example.com/")).agentSession(id))
                .isEqualTo("https://vuestra.example.com/agent-sessions/" + id);
        assertThat(new UiLinks(Optional.empty()).agentSession(id)).isNull();
    }

    @Test
    void returnsNoLinksWithoutBaseUrl() {
        assertThat(new UiLinks(Optional.empty()).project("vuestra")).isNull();
        assertThat(new UiLinks(Optional.of(" ")).issue("vuestra", "VUE-12")).isNull();
    }
}
