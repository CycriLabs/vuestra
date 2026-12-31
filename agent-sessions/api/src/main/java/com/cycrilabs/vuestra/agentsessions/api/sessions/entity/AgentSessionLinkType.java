package com.cycrilabs.vuestra.agentsessions.api.sessions.entity;

/**
 * What a session is linked to. GitHub issues and pull requests are identified by their URL, Vuestra
 * issues by their ID.
 */
public enum AgentSessionLinkType {
    GITHUB_ISSUE,
    GITHUB_PULL_REQUEST,
    VUESTRA_ISSUE
}
