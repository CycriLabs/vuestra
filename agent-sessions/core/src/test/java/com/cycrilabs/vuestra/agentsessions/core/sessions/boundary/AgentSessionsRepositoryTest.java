package com.cycrilabs.vuestra.agentsessions.core.sessions.boundary;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Set;

import org.junit.jupiter.api.Test;

class AgentSessionsRepositoryTest {
    @Test
    void blankFilterValuesAreIgnored() {
        assertThat(AgentSessionsRepository.notBlank(null)).isEmpty();
        assertThat(AgentSessionsRepository.notBlank(Set.of(" "))).isEmpty();
        assertThat(AgentSessionsRepository.notBlank(Set.of("", "backend")))
                .containsExactly("backend");
    }
}
