package com.cycrilabs.vuestra.projects.core.permissions;

import java.util.List;

import jakarta.enterprise.context.ApplicationScoped;

import com.cycrilabs.vuestra.access.api.permissions.boundary.PermissionProvider;
import com.cycrilabs.vuestra.access.api.permissions.entity.PermissionDefinition;
import com.cycrilabs.vuestra.projects.api.permissions.ProjectsPermissions;

@ApplicationScoped
class ProjectsPermissionProvider implements PermissionProvider {
    @Override
    public List<PermissionDefinition> permissions() {
        return List.of(
                new PermissionDefinition(ProjectsPermissions.PROJECTS_CREATE,
                        ProjectsPermissions.MODULE, "Create projects"),
                new PermissionDefinition(ProjectsPermissions.ISSUES_CREATE,
                        ProjectsPermissions.MODULE, "Create issues in projects"),
                new PermissionDefinition(ProjectsPermissions.WORKFLOWS_MANAGE,
                        ProjectsPermissions.MODULE, "Manage shared and standard workflows")
        );
    }
}
