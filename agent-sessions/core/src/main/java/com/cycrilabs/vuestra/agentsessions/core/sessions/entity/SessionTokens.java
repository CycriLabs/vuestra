package com.cycrilabs.vuestra.agentsessions.core.sessions.entity;

import java.time.Instant;

/**
 * The attributes of a session that its statistics need.
 *
 * @param usage
 *         {@code null} or without numbers if the tokens are not known
 */
public record SessionTokens(Instant startTime, String agentRole, String repository, String model,
        TokenUsage usage) {
}
