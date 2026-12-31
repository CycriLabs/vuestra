package com.cycrilabs.vuestra.agentsessions.api.sessions.entity;

import jakarta.validation.constraints.PositiveOrZero;

import lombok.Getter;
import lombok.Setter;

/**
 * The tokens a session used; each number is optional.
 */
@Getter
@Setter
public class TokenUsageDTO {
    @PositiveOrZero
    private Long input;
    @PositiveOrZero
    private Long output;
    @PositiveOrZero
    private Long cacheRead;
    @PositiveOrZero
    private Long cacheWrite;
}
