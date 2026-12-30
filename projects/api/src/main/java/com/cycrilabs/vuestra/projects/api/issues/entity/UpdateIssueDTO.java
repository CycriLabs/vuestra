package com.cycrilabs.vuestra.projects.api.issues.entity;

import java.time.LocalDate;
import java.util.UUID;

import jakarta.validation.constraints.PositiveOrZero;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateIssueDTO {
    private String title;
    private String description;
    private IssueType type;
    private IssuePriority priority;
    private LocalDate startDate;
    private LocalDate dueDate;
    /**
     * Estimation in minutes for working on the issue.
     */
    @PositiveOrZero
    private Long estimation;
    private String milestoneId;
    /**
     * Person ID of the assignee; {@code null} keeps the assignee, blank removes it.
     */
    private String assignee;
    private String parentId;
    private UUID workflowStateId;
    /**
     * ID of the sprint to plan the issue in; {@code null} keeps the sprint, blank moves the issue
     * into the backlog. Completed sprints are rejected.
     */
    private String sprintId;
}
