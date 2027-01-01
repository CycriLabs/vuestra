package com.cycrilabs.vuestra.mcp.core.agentsessions.control;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.fasterxml.jackson.databind.ObjectMapper;

import com.cycrilabs.vuestra.agentsessions.api.sessions.entity.AgentSessionDTO;
import com.cycrilabs.vuestra.agentsessions.api.sessions.entity.AgentSessionLinkDTO;
import com.cycrilabs.vuestra.agentsessions.api.sessions.entity.AgentSessionLinkType;
import com.cycrilabs.vuestra.agentsessions.api.sessions.entity.AgentSessionStatus;
import com.cycrilabs.vuestra.agentsessions.api.sessions.entity.TokenUsageDTO;
import com.cycrilabs.vuestra.mcp.core.agentsessions.entity.AgentSessionSummaryView;
import com.cycrilabs.vuestra.mcp.core.agentsessions.entity.AgentSessionView;
import com.cycrilabs.vuestra.mcp.core.agentsessions.entity.SessionLinkView;
import com.cycrilabs.vuestra.mcp.core.infrastructure.UiLinks;
import com.cycrilabs.vuestra.projects.api.issues.entity.IssueDTO;
import com.cycrilabs.vuestra.projects.api.projects.entity.ProjectDTO;

class AgentSessionViewsTest {
    private static final String BASE_URL = "https://vuestra.example.com";
    private static final String PULL_REQUEST = "https://github.com/owner/repository/pull/1";
    private static final UUID ISSUE_ID = UUID.randomUUID();

    private final AgentSessionViews views = new AgentSessionViews(
            new UiLinks(Optional.of(BASE_URL)));

    private static AgentSessionDTO session() {
        final AgentSessionDTO session = new AgentSessionDTO();
        session.setId(UUID.randomUUID());
        session.setTitle("Add a search");
        session.setAgentRole("backend");
        session.setStatus(AgentSessionStatus.COMPLETED);
        session.setProjectSlug("web");
        session.setRepository("owner/repository");
        session.setBranch("feat/search");
        session.setStartTime(Instant.parse("2026-12-01T08:00:00Z"));
        session.setEndTime(Instant.parse("2026-12-01T09:00:00Z"));
        session.setTool("Claude Code");
        session.setToolVersion("1.0");
        session.setModel("model");
        session.setParentId(UUID.randomUUID());
        session.setHandoffSummary("## Open points\n" + "x".repeat(100_000) + "\nlast one");
        session.getLinks().add(new AgentSessionLinkDTO(AgentSessionLinkType.GITHUB_PULL_REQUEST,
                PULL_REQUEST, null));
        session.getLinks().add(new AgentSessionLinkDTO(AgentSessionLinkType.VUESTRA_ISSUE, null,
                ISSUE_ID));
        return session;
    }

    private static Map<UUID, IssueDTO> issues() {
        final ProjectDTO project = new ProjectDTO();
        project.setSlug("web");
        final IssueDTO issue = new IssueDTO();
        issue.setBusinessId("WEB-12");
        issue.setTitle("Search");
        issue.setProject(project);
        return Map.of(ISSUE_ID, issue);
    }

    @Test
    void mapsTheSummaryOfASession() {
        final AgentSessionDTO session = session();

        assertThat(views.summary(session, issues())).isEqualTo(new AgentSessionSummaryView(
                session.getId(), "Add a search", "backend", "COMPLETED", "web",
                "owner/repository", "feat/search", session.getStartTime(), session.getEndTime(),
                List.of(new SessionLinkView("GITHUB_PULL_REQUEST", null, null, null,
                                PULL_REQUEST),
                        new SessionLinkView("VUESTRA_ISSUE", "web", "WEB-12", "Search",
                                BASE_URL + "/projects/web/issues/WEB-12")),
                true, BASE_URL + "/agent-sessions/" + session.getId()));
    }

    @Test
    void mapsTheDetailsWithTheCompleteHandoffSummary() {
        final AgentSessionDTO session = session();
        final TokenUsageDTO usage = new TokenUsageDTO();
        usage.setInput(10L);
        usage.setOutput(20L);
        session.setTokenUsage(usage);

        final AgentSessionView view = views.details(session, issues());

        assertThat(view.handoffSummary()).isEqualTo(session.getHandoffSummary());
        assertThat(view.tool()).isEqualTo("Claude Code");
        assertThat(view.toolVersion()).isEqualTo("1.0");
        assertThat(view.model()).isEqualTo("model");
        assertThat(view.tokenUsage())
                .isEqualTo(new AgentSessionView.TokenUsage(10L, 20L, null, null));
        assertThat(view.parentSession()).isEqualTo(session.getParentId());
        assertThat(view.links()).isEqualTo(views.summary(session, issues()).links());
        assertThat(view.link()).isEqualTo(BASE_URL + "/agent-sessions/" + session.getId());
    }

    @Test
    void leavesOutLinksToIssuesThatCannotBeRead() {
        assertThat(views.summary(session(), Map.of()).links())
                .extracting(SessionLinkView::type)
                .containsExactly("GITHUB_PULL_REQUEST");
    }

    @Test
    void leavesOutMissingValues() {
        final AgentSessionDTO session = new AgentSessionDTO();
        session.setTitle("Running");
        session.setStatus(AgentSessionStatus.RUNNING);
        final AgentSessionViews withoutUi = new AgentSessionViews(new UiLinks(Optional.empty()));
        final ObjectMapper json = new ObjectMapper();

        assertThat(json.valueToTree(withoutUi.summary(session, Map.of())).toString()).isEqualTo(
                "{\"title\":\"Running\",\"status\":\"RUNNING\",\"links\":[],"
                        + "\"hasHandoffSummary\":false}");
        assertThat(json.valueToTree(withoutUi.details(session, Map.of())).toString()).isEqualTo(
                "{\"title\":\"Running\",\"status\":\"RUNNING\",\"links\":[]}");
    }
}
