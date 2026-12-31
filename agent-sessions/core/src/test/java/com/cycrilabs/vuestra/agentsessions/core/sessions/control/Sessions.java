package com.cycrilabs.vuestra.agentsessions.core.sessions.control;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import com.cycrilabs.vuestra.agentsessions.api.sessions.entity.AgentSessionLinkDTO;
import com.cycrilabs.vuestra.agentsessions.api.sessions.entity.AgentSessionLinkType;
import com.cycrilabs.vuestra.agentsessions.api.sessions.entity.AgentSessionStatus;
import com.cycrilabs.vuestra.agentsessions.api.sessions.entity.StoreAgentSessionDTO;

/**
 * Valid sessions for tests.
 */
final class Sessions {
    static final Instant START = Instant.parse("2026-12-30T08:00:00Z");

    private Sessions() {
    }

    static StoreAgentSessionDTO completed(final AgentSessionLinkDTO... links) {
        final StoreAgentSessionDTO session = new StoreAgentSessionDTO();
        session.setExternalId("session-1");
        session.setTool("Claude Code");
        session.setToolVersion("2.0.0");
        session.setAgentRole("backend");
        session.setTitle("Archive sessions");
        session.setRepository("CycriLabs/vuestra");
        session.setBranch("feat/agent-sessions");
        session.setStartTime(START);
        session.setEndTime(START.plusSeconds(3600));
        session.setStatus(AgentSessionStatus.COMPLETED);
        session.setLinks(List.of(links));
        return session;
    }

    static AgentSessionLinkDTO pullRequest(final String url) {
        return new AgentSessionLinkDTO(AgentSessionLinkType.GITHUB_PULL_REQUEST, url, null);
    }

    static AgentSessionLinkDTO vuestraIssue(final UUID id) {
        return new AgentSessionLinkDTO(AgentSessionLinkType.VUESTRA_ISSUE, null, id);
    }
}
