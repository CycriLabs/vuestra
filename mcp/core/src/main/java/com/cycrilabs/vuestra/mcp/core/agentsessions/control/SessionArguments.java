package com.cycrilabs.vuestra.mcp.core.agentsessions.control;

import java.util.UUID;

import io.quarkiverse.mcp.server.ToolCallException;

/**
 * Checks the arguments of the session tools before they are used in a query.
 */
public final class SessionArguments {
    private SessionArguments() {
    }

    /**
     * Checks the arguments that select the work a session belongs to. The query takes one link, and
     * the ID of an issue is only unique within its project.
     *
     * @throws ToolCallException if they cannot be combined
     */
    public static void checkLink(final String link, final String project, final String issue) {
        if (isBlank(project) && !isBlank(issue)) {
            throw new ToolCallException("An issue needs its project: pass the slug of the project "
                    + "as project, too.");
        }
        if (!isBlank(project) && isBlank(issue)) {
            throw new ToolCallException("Sessions cannot be filtered by project alone: pass an "
                    + "issue of the project, too, or leave out project.");
        }
        if (!isBlank(link) && !isBlank(issue)) {
            throw new ToolCallException("Pass either link or project and issue, not both.");
        }
    }

    /**
     * @throws ToolCallException if the value is not the ID of a session
     */
    public static UUID sessionId(final String value) {
        try {
            return UUID.fromString(value.strip());
        } catch (final IllegalArgumentException e) {
            throw new ToolCallException(String.format("Invalid session '%s': use the id of a "
                    + "session from search_agent_sessions.", value), e);
        }
    }

    private static boolean isBlank(final String value) {
        return value == null || value.isBlank();
    }
}
