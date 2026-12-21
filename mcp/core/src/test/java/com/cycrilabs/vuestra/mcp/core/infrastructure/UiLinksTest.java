package com.cycrilabs.vuestra.mcp.core.infrastructure;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Optional;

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
    void returnsNoLinksWithoutBaseUrl() {
        assertThat(new UiLinks(Optional.empty()).project("vuestra")).isNull();
        assertThat(new UiLinks(Optional.of(" ")).issue("vuestra", "VUE-12")).isNull();
    }
}
