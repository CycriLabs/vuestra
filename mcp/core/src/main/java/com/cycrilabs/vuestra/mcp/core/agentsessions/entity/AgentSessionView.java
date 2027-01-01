package com.cycrilabs.vuestra.mcp.core.agentsessions.entity;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * A session with its details. Transcript and files are left out on purpose: they are too large for
 * the context of a model.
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
 * @param tool the tool the agent ran in, e.g. {@code Claude Code}
 * @param toolVersion the version of the tool, if known
 * @param model the model of the agent, if known
 * @param tokenUsage the tokens the session used, if known
 * @param parentSession the ID of the session that started this one, if the user may read it
 * @param links the work the session belongs to
 * @param handoffSummary the complete summary the agent wrote at the end, Markdown
 * @param link the session in vuestra-ui, if the UI base URL is configured
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record AgentSessionView(UUID id, String title, String role, String status, String project,
        String repository, String branch, Instant startTime, Instant endTime, String tool,
        String toolVersion, String model, TokenUsage tokenUsage, UUID parentSession,
        List<SessionLinkView> links, String handoffSummary, String link) {
    /**
     * The tokens a session used; unknown numbers are left out.
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record TokenUsage(Long input, Long output, Long cacheRead, Long cacheWrite) {
    }
}
