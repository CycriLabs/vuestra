package com.cycrilabs.vuestra.projects.api.sprints.entity;

import java.util.UUID;

import lombok.Getter;
import lombok.Setter;

/**
 * DTO for completing the active sprint. The unfinished issues of the sprint, i.e. those not in a
 * {@code DONE} workflow state, are moved into the target.
 */
@Getter
@Setter
public class CompleteSprintDTO {
    /**
     * Planned sprint of the project to move the unfinished issues into, {@code null} to move them
     * into the backlog.
     */
    private UUID targetSprintId;
}
