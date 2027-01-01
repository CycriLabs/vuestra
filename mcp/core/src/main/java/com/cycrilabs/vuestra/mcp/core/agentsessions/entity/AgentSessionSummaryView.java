package com.cycrilabs.vuestra.mcp.core.agentsessions.entity;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * A session in a list of sessions.
 *
 * @param id the ID of the session
 * @param title the title of the session
 * @param role the role of the agent, if any
 * @param status RUNNING, COMPLETED, FAILED or CANCELLED
 * @param project the slug of the project of the session, if any and the user may know it
 * @param repository the repository the agent worked in, if any
 * @param branch the branch the agent worked on, if any
 * @param startTime when the session started
 * @param endTime when the session ended, if it did
 * @param links the work the session belongs to
 * @param hasHandoffSummary whether the details of the session contain a handoff summary
 * @param link the session in vuestra-ui, if the UI base URL is configured
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record AgentSessionSummaryView(UUID id, String title, String role, String status,
        String project, String repository, String branch, Instant startTime, Instant endTime,
        List<SessionLinkView> links, boolean hasHandoffSummary, String link) {
}
