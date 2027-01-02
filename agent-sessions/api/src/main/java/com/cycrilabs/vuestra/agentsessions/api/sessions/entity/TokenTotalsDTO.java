package com.cycrilabs.vuestra.agentsessions.api.sessions.entity;

import lombok.Getter;
import lombok.Setter;

/**
 * Sums of tokens; a missing number of a session counts as 0.
 */
@Getter
@Setter
public class TokenTotalsDTO {
    private long input;
    private long output;
    private long cacheRead;
    private long cacheWrite;
    /**
     * The sum of the four numbers.
     */
    private long total;
}
