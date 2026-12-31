package com.cycrilabs.vuestra.agentsessions.api.sessions.entity;

import java.time.Instant;
import java.util.Set;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import com.cycrilabs.vuestra.service.api.common.PageRequestDTO;

/**
 * Filters of the sessions; all given filters must match.
 */
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
public class AgentSessionsRequestDTO extends PageRequestDTO {
    /**
     * Text contained in the title or the handoff summary, case ignored.
     */
    private String search;
    /**
     * The repository, case ignored.
     */
    private String repository;
    private String branch;
    private Set<String> agentRoles;
    private Set<AgentSessionStatus> statuses;
    /**
     * Only sessions started at or after this time.
     */
    private Instant startedFrom;
    /**
     * Only sessions started before this time.
     */
    private Instant startedTo;
    /**
     * URL of a GitHub issue or pull request in any spelling, or ID of a Vuestra issue.
     */
    private String link;
}
