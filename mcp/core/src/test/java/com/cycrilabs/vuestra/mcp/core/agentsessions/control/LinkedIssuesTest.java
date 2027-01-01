package com.cycrilabs.vuestra.mcp.core.agentsessions.control;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.agentsessions.api.sessions.entity.AgentSessionDTO;
import com.cycrilabs.vuestra.agentsessions.api.sessions.entity.AgentSessionLinkDTO;
import com.cycrilabs.vuestra.agentsessions.api.sessions.entity.AgentSessionLinkType;
import com.cycrilabs.vuestra.orchestrator.api.business.query.projects.boundary.IssuesQueryService;
import com.cycrilabs.vuestra.projects.api.issues.entity.IssueDTO;
import com.cycrilabs.vuestra.projects.api.issues.entity.IssuesRequestDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.common.PageRequestDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;
import com.cycrilabs.vuestra.service.api.exception.NoSuchEntityException;

class LinkedIssuesTest {
    private static final UUID READABLE = UUID.randomUUID();
    private static final UUID UNREADABLE = UUID.randomUUID();
    private static final UUID DELETED = UUID.randomUUID();

    private final List<UUID> read = new ArrayList<>();
    private final LinkedIssues linkedIssues = new LinkedIssues(new IssuesQueryService() {
        @Override
        public IssueDTO read(final UUID id) throws DataNotFoundException {
            read.add(id);
            if (id.equals(UNREADABLE)) {
                throw new NoSuchEntityException("Issue not found.");
            }
            if (id.equals(DELETED)) {
                throw new DataNotFoundException("Issue", id.toString());
            }
            final IssueDTO issue = new IssueDTO();
            issue.setId(id);
            return issue;
        }

        @Override
        public ListDTO<IssueDTO> read(final IssuesRequestDTO requestParams) {
            throw new UnsupportedOperationException();
        }

        @Override
        public ListDTO<IssueDTO> readChildren(final UUID id, final PageRequestDTO requestParams) {
            throw new UnsupportedOperationException();
        }
    });

    private static AgentSessionDTO session(final UUID... issueIds) {
        final AgentSessionDTO session = new AgentSessionDTO();
        session.getLinks().add(new AgentSessionLinkDTO(AgentSessionLinkType.GITHUB_ISSUE,
                "https://github.com/owner/repository/issues/1", null));
        for (final UUID issueId : issueIds) {
            session.getLinks().add(new AgentSessionLinkDTO(AgentSessionLinkType.VUESTRA_ISSUE,
                    null, issueId));
        }
        return session;
    }

    @Test
    void readsEachIssueOnce() {
        assertThat(linkedIssues.read(List.of(session(READABLE), session(READABLE))))
                .containsOnlyKeys(READABLE);
        assertThat(read).containsExactly(READABLE);
    }

    @Test
    void leavesOutIssuesThatCannotBeRead() {
        assertThat(linkedIssues.read(List.of(session(UNREADABLE, DELETED, READABLE))))
                .containsOnlyKeys(READABLE);
    }

    @Test
    void readsNothingWithoutVuestraIssues() {
        assertThat(linkedIssues.read(List.of(session()))).isEmpty();
        assertThat(read).isEmpty();
    }
}
