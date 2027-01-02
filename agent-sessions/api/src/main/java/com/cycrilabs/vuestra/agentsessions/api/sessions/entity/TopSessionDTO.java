package com.cycrilabs.vuestra.agentsessions.api.sessions.entity;

import java.time.Instant;
import java.util.UUID;

import lombok.Getter;
import lombok.Setter;

/**
 * A session among those with the most tokens, without its project and links.
 */
@Getter
@Setter
public class TopSessionDTO {
    private UUID id;
    private String title;
    private String agentRole;
    private String repository;
    private String model;
    private Instant startTime;
    private TokenTotalsDTO tokens;
}
