package com.cycrilabs.vuestra.projects.client.rest.issues.entity;

import java.util.Set;
import java.util.UUID;

import jakarta.ws.rs.QueryParam;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import com.cycrilabs.vuestra.jax.rs.ext.list.ListRequestParamDTO;
import com.cycrilabs.vuestra.projects.api.issues.entity.IssuePriority;
import com.cycrilabs.vuestra.projects.api.issues.entity.IssueType;
import com.cycrilabs.vuestra.projects.api.workflows.entity.WorkflowStateCategory;

@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
public class IssuesRequestParamDTO extends ListRequestParamDTO {
    /**
     * Filter by parent issue IDs. If specified, only issues that have a parent issue with one of
     * the specified IDs will be returned.
     */
    @QueryParam("parent")
    private Set<UUID> parents;
    /**
     * Filter by project IDs. If specified, only issues that belong to one of the specified
     * projects will be returned.
     */
    @QueryParam("project")
    private Set<UUID> projects;
    /**
     * Filter by workflow state IDs. If specified, only issues in one of the specified workflow
     * states will be returned.
     */
    @QueryParam("state")
    private Set<UUID> workflowStates;
    /**
     * Filter by assignees. If specified, only issues assigned to one of the specified assignees
     * will be returned.
     */
    @QueryParam("assignee")
    private Set<String> assignees;
    /**
     * Filter by issue types. If specified, only issues of one of the specified types will be
     * returned.
     */
    @QueryParam("type")
    private Set<IssueType> types;
    /**
     * Filter by priorities. If specified, only issues with one of the specified priorities will
     * be returned.
     */
    @QueryParam("priority")
    private Set<IssuePriority> priorities;
    /**
     * Filter by sprint IDs. If specified, only issues planned in one of the specified sprints will
     * be returned. Combined with {@code backlog=true}, issues in the backlog are returned as well.
     */
    @QueryParam("sprint")
    private Set<UUID> sprints;
    /**
     * Filter by the backlog. If {@code true}, only issues without sprint will be returned.
     * Combined with {@code sprint}, issues of these sprints are returned as well.
     */
    @QueryParam("backlog")
    private Boolean backlog;
    /**
     * Filter by workflow state categories ({@code TODO}, {@code IN_PROGRESS}, {@code DONE}). If
     * specified, only issues in a workflow state of one of the specified categories will be
     * returned.
     */
    @QueryParam("category")
    private Set<WorkflowStateCategory> categories;
    /**
     * Filter by text. If specified, only issues whose title or business ID contains the text,
     * case ignored, will be returned.
     */
    @QueryParam("search")
    private String search;
}
