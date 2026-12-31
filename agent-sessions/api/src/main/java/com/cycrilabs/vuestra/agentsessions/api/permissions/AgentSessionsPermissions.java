package com.cycrilabs.vuestra.agentsessions.api.permissions;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/**
 * Permissions of the agent-sessions module, granted through roles and checked with
 * {@code @RolesAllowed}.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class AgentSessionsPermissions {
    public static final String MODULE = "agent-sessions";

    public static final String AGENT_SESSIONS_CREATE = "agent-sessions.create";
}
