package com.cycrilabs.vuestra.projects.api.access.boundary;

import java.util.Collection;
import java.util.Set;
import java.util.UUID;

import jakarta.validation.constraints.NotNull;

import com.cycrilabs.vuestra.acl.ext.context.AccessContext;
import com.cycrilabs.vuestra.acl.ext.dto.AccessDTO;
import com.cycrilabs.vuestra.acl.ext.dto.TransferOwnershipDTO;
import com.cycrilabs.vuestra.acl.ext.dto.UpdateAccessDTO;
import com.cycrilabs.vuestra.acl.ext.entity.Permission;
import com.cycrilabs.vuestra.projects.api.permissions.ProjectsPermissions;
import com.cycrilabs.vuestra.service.api.exception.AccessDeniedException;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

/**
 * Checks the access to projects and to the parts of projects. Issues, milestones, sprints, kanban
 * boards, comments and attachments have no access control of their own: reading them requires
 * {@link Permission#READ} on their project, changing them {@link Permission#WRITE}.
 * <p>
 * Each method throws a {@link DataNotFoundException} if the user may not even read the project,
 * and an {@link AccessDeniedException} if the user may read it but lacks the required permission.
 */
public interface ProjectAccessService {
    /**
     * Require a permission on the project.
     *
     * @return the effective permission
     */
    @NotNull
    Permission requireProject(@NotNull String slug, @NotNull AccessContext context,
            @NotNull Permission required) throws DataNotFoundException;

    /**
     * Require a permission on the project of the issue.
     *
     * @return the effective permission
     */
    @NotNull
    Permission requireIssue(@NotNull UUID issueId, @NotNull AccessContext context,
            @NotNull Permission required) throws DataNotFoundException;

    /**
     * Require a permission on the project of the milestone.
     *
     * @return the effective permission
     */
    @NotNull
    Permission requireMilestone(@NotNull UUID milestoneId, @NotNull AccessContext context,
            @NotNull Permission required) throws DataNotFoundException;

    /**
     * Require that the user may change and delete the workflow:
     * <ul>
     *     <li>used by one project: {@link Permission#WRITE} on it</li>
     *     <li>used by several projects, or a standard workflow:
     *     {@link ProjectsPermissions#WORKFLOWS_MANAGE}</li>
     *     <li>not used by a project: its creator, or
     *     {@link ProjectsPermissions#WORKFLOWS_MANAGE}</li>
     * </ul>
     * All projects count that are not deleted, also those the user may not read. Without that
     * permission, a workflow the user has no relation to is reported as not found, unless it is a
     * standard workflow.
     *
     * @param managesWorkflows
     *         whether the user holds {@link ProjectsPermissions#WORKFLOWS_MANAGE}
     */
    void requireWorkflow(@NotNull UUID workflowId, @NotNull AccessContext context,
            boolean managesWorkflows) throws DataNotFoundException;

    /**
     * Require that the user may attach the workflow to a project: it is a standard workflow, or
     * the user may change it, see {@link #requireWorkflow(UUID, AccessContext, boolean)}. The
     * workflow the project already uses requires nothing. The caller checks the access to the
     * project.
     *
     * @param slug
     *         the project that should use the workflow; {@code null} for a new project
     * @param managesWorkflows
     *         whether the user holds {@link ProjectsPermissions#WORKFLOWS_MANAGE}
     */
    void requireAttachableWorkflow(@NotNull UUID workflowId, String slug,
            @NotNull AccessContext context, boolean managesWorkflows)
            throws DataNotFoundException;

    /**
     * The slugs of the given ones whose project the context holds at least the required permission
     * on; projects that do not exist are left out.
     */
    @NotNull
    Set<String> filterProjects(@NotNull Collection<String> slugs, @NotNull AccessContext context,
            @NotNull Permission required);

    /**
     * The issues of the given ones whose project the context holds at least the required
     * permission on; issues that do not exist are left out.
     */
    @NotNull
    Set<UUID> filterIssues(@NotNull Collection<UUID> issueIds, @NotNull AccessContext context,
            @NotNull Permission required);

    /**
     * Owner, visibility and entries of the project, without the names of the principals. Requires
     * {@link Permission#MANAGE}, as the entries tell who else uses the project.
     */
    @NotNull
    AccessDTO readAccess(@NotNull String slug, @NotNull AccessContext context)
            throws DataNotFoundException;

    /**
     * Replace visibility and entries of the project; requires {@link Permission#MANAGE}. The
     * caller checks that added persons exist.
     *
     * @return the saved access; without permission if the user removed their own access
     * @throws com.cycrilabs.vuestra.acl.ext.control.InvalidAccessException
     *         if a principal is contained twice
     * @throws DataNotFoundException
     *         if the project is not accessible, or an organization is added that the person is not
     *         employed by
     */
    @NotNull
    AccessDTO updateAccess(@NotNull String slug, @NotNull UpdateAccessDTO access,
            @NotNull AccessContext context) throws DataNotFoundException;

    /**
     * Transfer the ownership of the project; requires {@link Permission#MANAGE}, which a
     * person as previous owner keeps as an entry; if an organization was the owner, the current
     * person keeps it instead. The caller checks that a person as new owner exists.
     *
     * @return the saved access
     * @throws DataNotFoundException
     *         if the project is not accessible, or the person is not employed by the organization
     *         that should become the owner
     */
    @NotNull
    AccessDTO transferOwnership(@NotNull String slug, @NotNull TransferOwnershipDTO transfer,
            @NotNull AccessContext context) throws DataNotFoundException;
}
