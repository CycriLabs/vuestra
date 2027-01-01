package com.cycrilabs.vuestra.mcp.core.agentsessions.entity;

import java.util.List;

/**
 * The result of {@code search_agent_sessions}.
 *
 * @param sessions the matching sessions, the one started last first
 * @param total the number of matching sessions, which may exceed the listed ones
 */
public record AgentSessionsView(List<AgentSessionSummaryView> sessions, long total) {
}
