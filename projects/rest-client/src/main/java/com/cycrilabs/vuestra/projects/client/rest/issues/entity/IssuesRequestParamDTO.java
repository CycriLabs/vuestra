package com.cycrilabs.vuestra.projects.client.rest.issues.entity;

import java.util.List;
import java.util.Set;
import java.util.UUID;

import jakarta.ws.rs.QueryParam;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import com.cycrilabs.vuestra.jax.rs.ext.list.ListRequestParamDTO;
import com.cycrilabs.vuestra.projects.api.issues.entity.IssuePriority;
import com.cycrilabs.vuestra.projects.api.issues.entity.IssueSortField;
import com.cycrilabs.vuestra.projects.api.issues.entity.IssueType;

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
     * Comma separated list of fields to sort by, e.g. {@code sort=priority,-dueDate}. A field
     * prefixed with {@code -} is sorted in descending order, otherwise in ascending order. The
     * parameter can be repeated; the fields are applied in the given order. See
     * {@link IssueSortField} for the supported fields. If specified, it takes precedence over
     * {@code $sort}.
     */
    @QueryParam("sort")
    private List<String> orderBy;
}
