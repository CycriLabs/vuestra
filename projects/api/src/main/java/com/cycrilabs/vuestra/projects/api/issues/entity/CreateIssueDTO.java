package com.cycrilabs.vuestra.projects.api.issues.entity;

import java.time.LocalDateTime;
import java.util.UUID;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import lombok.Getter;
import lombok.Setter;

import com.cycrilabs.vuestra.projects.api.projects.entity.ProjectDTO;
import com.cycrilabs.vuestra.validation.groups.ValidationGroups;

@Getter
@Setter
public class CreateIssueDTO {
    @NotBlank
    private String title;
    @NotBlank(groups = ValidationGroups.All.class)
    @Size(max = Constants.MAX_IDENTIFIER_LENGTH, groups = ValidationGroups.All.class)
    private String businessId;
    private String description;
    @NotNull
    private IssueType type;
    @NotNull
    private IssuePriority priority;
    private LocalDateTime startDate;
    private LocalDateTime dueDate;
    /**
     * Estimation in minutes for working on the issue.
     */
    @PositiveOrZero
    private Long estimation;
    private ProjectDTO project;
    private String milestoneId;
    private String assignee;
    private String parentId;
    private UUID workflowStateId;
    /**
     * ID of the sprint to plan the issue in; {@code null} or blank puts the issue into the
     * backlog. Completed sprints are rejected.
     */
    private String sprintId;
    @NotNull
    private String creator;
}
