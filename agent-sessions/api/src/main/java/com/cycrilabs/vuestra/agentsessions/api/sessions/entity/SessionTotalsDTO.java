package com.cycrilabs.vuestra.agentsessions.api.sessions.entity;

import lombok.Getter;
import lombok.Setter;

/**
 * Number of sessions and the tokens they used.
 */
@Getter
@Setter
public class SessionTotalsDTO {
    private long sessions;
    /**
     * Number of the sessions without any token number; they are part of {@link #sessions}.
     */
    private long sessionsWithoutTokens;
    private TokenTotalsDTO tokens = new TokenTotalsDTO();
}
