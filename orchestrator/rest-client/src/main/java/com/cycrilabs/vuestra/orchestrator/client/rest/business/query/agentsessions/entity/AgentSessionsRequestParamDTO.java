package com.cycrilabs.vuestra.orchestrator.client.rest.business.query.agentsessions.entity;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;

import jakarta.ws.rs.QueryParam;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import com.cycrilabs.vuestra.acl.ext.entity.Permission;
import com.cycrilabs.vuestra.agentsessions.api.sessions.entity.AgentSessionStatus;
import com.cycrilabs.vuestra.jax.rs.ext.list.ListRequestParamDTO;

/**
 * Query parameters of the agent sessions; all given filters must match. The times are ISO 8601
 * instants, e.g. {@code 2026-11-12T00:00:00Z}. Sortable with {@code $sort} by {@code title},
 * {@code tool}, {@code agentRole}, {@code repository}, {@code branch}, {@code model},
 * {@code status}, {@code startTime}, {@code endTime}, {@code created}, {@code updated} and
 * {@code totalTokens}; without a sort, the sessions started last come first. Sessions without a
 * value in the sort field come last in ascending and first in descending order. With
 * {@code totalTokens}, the sum of the four token numbers, it is the other way round: sessions
 * without any number come first in ascending and last in descending order.
 */
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
public class AgentSessionsRequestParamDTO extends ListRequestParamDTO {
    /**
     * Text contained in the title or the handoff summary, case ignored.
     */
    @QueryParam("search")
    private String search;
    /**
     * The repository, case ignored.
     */
    @QueryParam("repository")
    private String repository;
    @QueryParam("branch")
    private String branch;
    /**
     * The role of the agent; can be repeated to match one of several.
     */
    @QueryParam("agentRole")
    private Set<String> agentRoles;
    /**
     * The status; can be repeated to match one of several.
     */
    @QueryParam("status")
    private Set<AgentSessionStatus> statuses;
    /**
     * Only sessions started at or after this time.
     */
    @QueryParam("startedFrom")
    private Instant startedFrom;
    /**
     * Only sessions started before this time.
     */
    @QueryParam("startedTo")
    private Instant startedTo;
    /**
     * URL of a GitHub issue or pull request in any spelling, or ID of a Vuestra issue. An issue the
     * user may not read finds only sessions the user may manage.
     */
    @QueryParam("link")
    private String link;
    /**
     * ID of a session, to list its child sessions: those of the same owner whose
     * {@code parentExternalId} is its external ID. The list is empty if the session does not exist
     * or the user may not read it.
     */
    @QueryParam("parentId")
    private UUID parentId;
    /**
     * Only sessions the user has at least this permission on: {@code READ}, {@code WRITE} or
     * {@code MANAGE}.
     */
    @QueryParam("permission")
    private Permission permission;
}
