package com.cycrilabs.vuestra.orchestrator.core.business.command.agentsessions.control;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Arrays;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.agentsessions.api.sessions.entity.AgentSessionLinkDTO;
import com.cycrilabs.vuestra.agentsessions.api.sessions.entity.AgentSessionLinkType;
import com.cycrilabs.vuestra.agentsessions.api.sessions.entity.StoreAgentSessionDTO;

class AgentSessionReferencesTest {
    private static final UUID READABLE = UUID.randomUUID();

    @Test
    void theIssuesOfIncompleteLinksAreLeftOut() {
        final StoreAgentSessionDTO session = new StoreAgentSessionDTO();
        session.setLinks(Arrays.asList(null, new AgentSessionLinkDTO(),
                new AgentSessionLinkDTO(AgentSessionLinkType.VUESTRA_ISSUE, null, READABLE)));
        assertThat(AgentSessionReferences.issueIds(session)).containsExactly(READABLE);

        session.setLinks(null);
        assertThat(AgentSessionReferences.issueIds(session)).isEmpty();
    }
}
