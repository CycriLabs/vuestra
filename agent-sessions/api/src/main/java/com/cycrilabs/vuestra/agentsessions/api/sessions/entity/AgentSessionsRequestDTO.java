package com.cycrilabs.vuestra.agentsessions.api.sessions.entity;

import java.time.Instant;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import com.cycrilabs.vuestra.acl.ext.entity.Permission;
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
     * The sort field for the sum of all token numbers, which is no attribute of a session. A
     * missing number counts as 0; sessions without any number come last in descending and first in
     * ascending order.
     */
    public static final String SORT_TOTAL_TOKENS = "totalTokens";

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
    /**
     * Whether the user may read the Vuestra issue of {@link #link}. If not, only sessions the user
     * may manage match, as others would reveal that they refer to the issue.
     */
    private boolean linkedIssueReadable;
    /**
     * Only child sessions of the session with this ID: those of the same owner that name it as
     * parent. If the user may not read the parent or it does not exist, no session matches.
     */
    private UUID parentId;
    /**
     * Only sessions the user has at least this permission on; {@code null} for all readable ones.
     */
    private Permission permission;

    /**
     * The Vuestra issue of {@link #link}, if it is the ID of one.
     */
    public Optional<UUID> linkedIssueId() {
        if (link == null) {
            return Optional.empty();
        }
        try {
            return Optional.of(UUID.fromString(link.strip()));
        } catch (final IllegalArgumentException e) {
            return Optional.empty();
        }
    }
}
