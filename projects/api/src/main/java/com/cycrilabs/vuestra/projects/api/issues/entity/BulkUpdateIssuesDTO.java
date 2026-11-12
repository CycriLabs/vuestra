package com.cycrilabs.vuestra.projects.api.issues.entity;

import java.util.List;
import java.util.UUID;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import lombok.Getter;
import lombok.Setter;

/**
 * Change of several issues, which may belong to different projects. Fields left {@code null} are
 * kept.
 */
@Getter
@Setter
public class BulkUpdateIssuesDTO {
    @NotNull(message = "Issue IDs list cannot be null")
    @NotEmpty(message = "Issue IDs list cannot be empty")
    @Size(max = 1000, message = "Cannot update more than 1000 issues at once")
    private List<UUID> issueIds;
    /**
     * State to move the issues to. It has to be part of each issue's workflow and reachable from
     * the issue's current state; issues already in the state are kept.
     */
    private UUID workflowStateId;
    /**
     * Person to assign the issues to; blank unassigns them.
     */
    private String assignee;
}
