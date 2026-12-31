package com.cycrilabs.vuestra.projects.api.permissions;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/**
 * Permissions of the projects module, granted through roles and checked with
 * {@code @RolesAllowed}.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class ProjectsPermissions {
    public static final String MODULE = "projects";

    public static final String PROJECTS_CREATE = "projects.create";
    public static final String ISSUES_CREATE = "issues.create";
    /**
     * Change and delete workflows that several projects use, standard workflows and unused
     * workflows of others, and mark workflows as standard.
     */
    public static final String WORKFLOWS_MANAGE = "workflows.manage";
}
