package com.cycrilabs.vuestra.projects.api.issues.entity;

import java.time.LocalDate;
import java.util.UUID;

import lombok.Getter;
import lombok.Setter;

import com.cycrilabs.vuestra.projects.api.milestones.entity.MilestoneDTO;
import com.cycrilabs.vuestra.projects.api.projects.entity.ProjectDTO;
import com.cycrilabs.vuestra.projects.api.workflows.entity.WorkflowStateDTO;
import com.cycrilabs.vuestra.service.api.common.BaseDTO;

@Getter
@Setter
public class IssueDTO extends BaseDTO {
    private UUID id;
    private String title;
    private String businessId;
    private String description;
    private IssueType type;
    private IssuePriority priority;
    private LocalDate startDate;
    private LocalDate dueDate;
    /**
     * Estimation in minutes for working on the issue.
     */
    private Long estimation;
    private ProjectDTO project;
    private MilestoneDTO milestone;
    private String assignee;
    private String parentId;
    private UUID workflowStateId;
    private WorkflowStateDTO workflowState;
    /**
     * Sprint of the issue, {@code null} if the issue is in the backlog.
     */
    private UUID sprintId;
    /**
     * Position of the issue among the issues of its project: issues are ordered by comparing
     * their ranks as strings by character codes (not by locale), e.g. with sort {@code rank}.
     */
    private String rank;
}
