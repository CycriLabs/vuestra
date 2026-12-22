package com.cycrilabs.vuestra.projects.api.access.boundary;

import java.util.Collection;
import java.util.Set;
import java.util.UUID;

import jakarta.validation.constraints.NotNull;

import com.cycrilabs.vuestra.acl.ext.context.AccessContext;
import com.cycrilabs.vuestra.acl.ext.entity.Permission;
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
     * The issues of the given ones whose project the context holds at least the required
     * permission on; issues that do not exist are left out.
     */
    @NotNull
    Set<UUID> filterIssues(@NotNull Collection<UUID> issueIds, @NotNull AccessContext context,
            @NotNull Permission required);
}
