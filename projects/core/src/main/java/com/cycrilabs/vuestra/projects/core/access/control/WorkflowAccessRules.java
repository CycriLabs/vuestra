package com.cycrilabs.vuestra.projects.core.access.control;

import java.text.MessageFormat;
import java.util.Collection;
import java.util.Optional;
import java.util.UUID;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import com.cycrilabs.vuestra.acl.ext.context.AccessContext;
import com.cycrilabs.vuestra.acl.ext.control.AccessEvaluator;
import com.cycrilabs.vuestra.acl.ext.control.AccessGuard;
import com.cycrilabs.vuestra.acl.ext.entity.Permission;
import com.cycrilabs.vuestra.projects.api.permissions.ProjectsPermissions;
import com.cycrilabs.vuestra.projects.core.projects.entity.Project;
import com.cycrilabs.vuestra.projects.core.workflows.entity.Workflow;
import com.cycrilabs.vuestra.service.api.exception.AccessDeniedException;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

/**
 * The rules who may change and delete a workflow, and who may attach it to a project. Workflows
 * have no access control of their own, the projects that use them decide.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
final class WorkflowAccessRules {
    private static final String ENTITY_NAME = "Workflow";

    /**
     * Require that the user may change and delete the workflow. The messages do not tell which or
     * how many projects use it, as the user may not be able to read all of them.
     *
     * @param projects
     *         all projects that use the workflow and are not deleted
     * @param managesWorkflows
     *         whether the user holds {@link ProjectsPermissions#WORKFLOWS_MANAGE}
     * @throws DataNotFoundException
     *         if the user has no relation to the workflow
     * @throws AccessDeniedException
     *         if the user lacks the level on the project or the permission
     */
    static void requireChange(final Workflow workflow, final Collection<Project> projects,
            final AccessContext context, final boolean managesWorkflows)
            throws DataNotFoundException {
        final UUID id = workflow.getId();
        if (!workflow.isStandard() && projects.size() == 1) {
            AccessGuard.require(highestPermission(projects, context), Permission.WRITE,
                    ENTITY_NAME, id);
            return;
        }
        if (managesWorkflows) {
            return;
        }
        if (!workflow.isStandard()) {
            if (projects.isEmpty() && isCreator(workflow, context)) {
                return;
            }
            // not found for users that can read none of the projects
            AccessGuard.require(highestPermission(projects, context), Permission.READ,
                    ENTITY_NAME, id);
        }
        throw new AccessDeniedException(MessageFormat.format(
                "{0} \"{1}\" requires the permission {2}.", ENTITY_NAME, id,
                ProjectsPermissions.WORKFLOWS_MANAGE));
    }

    /**
     * Require that the user may attach the workflow to a project: everyone may attach a standard
     * workflow, others require that the user may change them.
     *
     * @see #requireChange(Workflow, Collection, AccessContext, boolean)
     */
    static void requireAttach(final Workflow workflow, final Collection<Project> projects,
            final AccessContext context, final boolean managesWorkflows)
            throws DataNotFoundException {
        if (!workflow.isStandard()) {
            requireChange(workflow, projects, context, managesWorkflows);
        }
    }

    private static boolean isCreator(final Workflow workflow, final AccessContext context) {
        return context.personId()
                .map(UUID::toString)
                .filter(personId -> personId.equals(workflow.getCreator()))
                .isPresent();
    }

    /**
     * The highest permission on one of the projects; empty if the user can read none of them.
     */
    private static Optional<Permission> highestPermission(final Collection<Project> projects,
            final AccessContext context) {
        return projects.stream()
                .map(project -> AccessEvaluator.effective(project, project.getAclEntries(),
                        context))
                .flatMap(Optional::stream)
                .reduce(Permission::highest);
    }
}
