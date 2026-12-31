package com.cycrilabs.vuestra.agentsessions.api.sessions.entity;

public enum AgentSessionStatus {
    /**
     * The agent is still working; the session has no end.
     */
    RUNNING,
    COMPLETED,
    FAILED,
    CANCELLED
}
