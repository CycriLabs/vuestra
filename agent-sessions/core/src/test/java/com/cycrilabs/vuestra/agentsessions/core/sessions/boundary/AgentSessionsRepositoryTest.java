package com.cycrilabs.vuestra.agentsessions.core.sessions.boundary;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Set;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.acl.ext.entity.Permission;
import com.cycrilabs.vuestra.agentsessions.api.sessions.entity.AgentSessionsRequestDTO;

class AgentSessionsRepositoryTest {
    @Test
    void blankFilterValuesAreIgnored() {
        assertThat(AgentSessionsRepository.notBlank(null)).isEmpty();
        assertThat(AgentSessionsRepository.notBlank(Set.of(" "))).isEmpty();
        assertThat(AgentSessionsRepository.notBlank(Set.of("", "backend")))
                .containsExactly("backend");
    }

    @Test
    void withoutThePermissionFilterAllReadableSessionsMatch() {
        final AgentSessionsRequestDTO filter = new AgentSessionsRequestDTO();
        assertThat(AgentSessionsRepository.requiredPermission(filter)).isEqualTo(Permission.READ);

        filter.setPermission(Permission.WRITE);
        assertThat(AgentSessionsRepository.requiredPermission(filter)).isEqualTo(Permission.WRITE);
    }
}
