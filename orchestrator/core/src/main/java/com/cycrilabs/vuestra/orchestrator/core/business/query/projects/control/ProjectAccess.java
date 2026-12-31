package com.cycrilabs.vuestra.orchestrator.core.business.query.projects.control;

import java.util.Collection;
import java.util.Set;
import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.acl.ext.context.AccessContext;
import com.cycrilabs.vuestra.acl.ext.entity.Permission;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.access.CurrentAccessContext;
import com.cycrilabs.vuestra.projects.api.access.boundary.ProjectAccessService;
import com.cycrilabs.vuestra.service.api.exception.AccessDeniedException;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;
import com.cycrilabs.vuestra.service.api.exception.NoSuchEntityException;

/**
 * Checks the access of the current request to projects and their parts, before queries and before
 * processes start; process tasks then work without checks. Users that may not read the project
 * get a {@link NoSuchEntityException} (404), users that may read it but lack the required
 * permission an {@link AccessDeniedException} (403).
 */
@RequiredArgsConstructor
@RequestScoped
public class ProjectAccess {
    private final ProjectAccessService projectAccessService;
    private final CurrentAccessContext currentAccessContext;

    /**
     * The access context of the current request.
     */
    public AccessContext context() {
        return currentAccessContext.get();
    }

    /**
     * Require a permission on the project.
     *
     * @return the effective permission
     */
    public Permission requireProject(final String slug, final Permission required) {
        try {
            return projectAccessService.requireProject(slug, context(), required);
        } catch (final DataNotFoundException e) {
            throw new NoSuchEntityException(e.getMessage());
        }
    }

    /**
     * Require a permission on the project of the issue.
     *
     * @return the effective permission
     */
    public Permission requireIssue(final UUID issueId, final Permission required) {
        try {
            return projectAccessService.requireIssue(issueId, context(), required);
        } catch (final DataNotFoundException e) {
            throw new NoSuchEntityException(e.getMessage());
        }
    }

    /**
     * Require a permission on the project of the milestone.
     *
     * @return the effective permission
     */
    public Permission requireMilestone(final UUID milestoneId, final Permission required) {
        try {
            return projectAccessService.requireMilestone(milestoneId, context(), required);
        } catch (final DataNotFoundException e) {
            throw new NoSuchEntityException(e.getMessage());
        }
    }

    /**
     * The slugs of the given ones whose project the current user holds at least the required
     * permission on; projects that do not exist are left out.
     */
    public Set<String> filterProjects(final Collection<String> slugs, final Permission required) {
        return projectAccessService.filterProjects(slugs, context(), required);
    }

    /**
     * The issues of the given ones whose project the current user holds at least the required
     * permission on; issues that do not exist are left out.
     */
    public Set<UUID> filterIssues(final Collection<UUID> issueIds, final Permission required) {
        return projectAccessService.filterIssues(issueIds, context(), required);
    }
}
