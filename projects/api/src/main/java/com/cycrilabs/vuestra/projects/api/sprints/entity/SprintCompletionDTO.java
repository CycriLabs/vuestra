package com.cycrilabs.vuestra.projects.api.sprints.entity;

import java.util.UUID;

import lombok.Getter;
import lombok.Setter;

/**
 * Summary of a completed sprint: its done issues, which stay in the sprint, and its unfinished
 * issues, which were moved into the target, with the sums of their estimations in minutes.
 */
@Getter
@Setter
public class SprintCompletionDTO {
    /**
     * The completed sprint.
     */
    private SprintDTO sprint;
    private long doneIssues;
    private long doneEstimation;
    private long movedIssues;
    private long movedEstimation;
    /**
     * Sprint the unfinished issues were moved into, {@code null} for the backlog.
     */
    private UUID targetSprintId;
}
