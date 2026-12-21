package com.cycrilabs.vuestra.projects.api.issues.entity;

import java.util.Set;
import java.util.UUID;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import com.cycrilabs.vuestra.projects.api.workflows.entity.WorkflowStateCategory;
import com.cycrilabs.vuestra.service.api.common.PageRequestDTO;

@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
public class IssuesRequestDTO extends PageRequestDTO {
    /**
     * Filter by parent issue IDs. If specified, only issues that have a parent issue with one of
     * the specified IDs will be returned.
     */
    private Set<UUID> parents;
    /**
     * Filter by project IDs. If specified, only issues that belong to one of the specified
     * projects will be returned.
     */
    private Set<UUID> projects;
    /**
     * Filter by workflow state IDs. If specified, only issues in one of the specified workflow
     * states will be returned.
     */
    private Set<UUID> workflowStates;
    /**
     * Filter by assignees. If specified, only issues assigned to one of the specified assignees
     * will be returned.
     */
    private Set<String> assignees;
    /**
     * Filter by issue types. If specified, only issues of one of the specified types will be
     * returned.
     */
    private Set<IssueType> types;
    /**
     * Filter by priorities. If specified, only issues with one of the specified priorities will
     * be returned.
     */
    private Set<IssuePriority> priorities;
    /**
     * Filter by sprint IDs. If specified, only issues planned in one of the specified sprints will
     * be returned. Combined with {@link #backlog}, issues in the backlog are returned as well.
     */
    private Set<UUID> sprints;
    /**
     * Filter by the backlog. If {@code true}, only issues without sprint will be returned.
     * Combined with {@link #sprints}, issues of these sprints are returned as well.
     */
    private Boolean backlog;
    /**
     * Filter by workflow state categories. If specified, only issues in a workflow state of one of
     * the specified categories will be returned, e.g. the open issues with {@code TODO} and
     * {@code IN_PROGRESS}.
     */
    private Set<WorkflowStateCategory> categories;
    /**
     * Filter by text. If specified, only issues whose title or business ID contains the text,
     * case ignored, will be returned.
     */
    private String search;
}
