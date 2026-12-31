package com.cycrilabs.vuestra.agentsessions.core.sessions.boundary;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Set;

import org.junit.jupiter.api.Test;

class AgentSessionsRepositoryTest {
    @Test
    void theSearchTextMatchesLiterally() {
        assertThat(AgentSessionsRepository.containsPattern("Session")).isEqualTo("%session%");
        assertThat(AgentSessionsRepository.containsPattern("100%_a\\b"))
                .isEqualTo("%100\\%\\_a\\\\b%");
    }

    @Test
    void blankFilterValuesAreIgnored() {
        assertThat(AgentSessionsRepository.notBlank(null)).isEmpty();
        assertThat(AgentSessionsRepository.notBlank(Set.of(" "))).isEmpty();
        assertThat(AgentSessionsRepository.notBlank(Set.of("", "backend")))
                .containsExactly("backend");
    }
}
