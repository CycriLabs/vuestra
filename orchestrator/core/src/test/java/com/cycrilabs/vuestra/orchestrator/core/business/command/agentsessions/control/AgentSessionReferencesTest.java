package com.cycrilabs.vuestra.orchestrator.core.business.command.agentsessions.control;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.Arrays;
import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.agentsessions.api.sessions.entity.AgentSessionLinkDTO;
import com.cycrilabs.vuestra.agentsessions.api.sessions.entity.AgentSessionLinkType;
import com.cycrilabs.vuestra.agentsessions.api.sessions.entity.StoreAgentSessionDTO;
import com.cycrilabs.vuestra.service.api.exception.NoSuchEntityException;

class AgentSessionReferencesTest {
    private static final UUID READABLE = UUID.randomUUID();
    private static final UUID OTHER = UUID.randomUUID();

    @Test
    void theIssuesOfIncompleteLinksAreLeftOut() {
        final StoreAgentSessionDTO session = new StoreAgentSessionDTO();
        session.setLinks(Arrays.asList(null, new AgentSessionLinkDTO(),
                new AgentSessionLinkDTO(AgentSessionLinkType.VUESTRA_ISSUE, null, READABLE)));
        assertThat(AgentSessionReferences.issueIds(session)).containsExactly(READABLE);

        session.setLinks(null);
        assertThat(AgentSessionReferences.issueIds(session)).isEmpty();
    }

    @Test
    void anIssueThatIsNotReadableIsNotFound() {
        assertThatCode(() -> AgentSessionReferences.requireAll(Set.of(READABLE),
                Set.of(READABLE))).doesNotThrowAnyException();
        assertThatThrownBy(() -> AgentSessionReferences.requireAll(Set.of(READABLE, OTHER),
                Set.of(READABLE)))
                .isInstanceOf(NoSuchEntityException.class)
                .hasMessage("Issue \"" + OTHER + "\" not found.");
    }
}
