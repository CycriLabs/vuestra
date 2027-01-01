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
 * The rules who may read a workflow, who may change and delete it, and who may attach it to a
 * project. Workflows have no access control of their own, the projects that use them decide.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class WorkflowAccessRules {
    private static final String ENTITY_NAME = "Workflow";

    /**
     * Require that the user may read the workflow:
     * <ul>
     *     <li>a standard workflow: everyone</li>
     *     <li>used by one project: {@link Permission#READ} on it</li>
     *     <li>used by several projects: {@link Permission#READ} on one of them, or
     *     {@link ProjectsPermissions#WORKFLOWS_MANAGE}</li>
     *     <li>not used by a project: its creator, or
     *     {@link ProjectsPermissions#WORKFLOWS_MANAGE}</li>
     * </ul>
     * {@code WorkflowsRepository} limits lists by the same rules.
     *
     * @param projects
     *         all projects that use the workflow and are not deleted
     * @param managesWorkflows
     *         whether the user holds {@link ProjectsPermissions#WORKFLOWS_MANAGE}
     * @throws DataNotFoundException
     *         if the user has no relation to the workflow
     */
    public static void requireRead(final Workflow workflow, final Collection<Project> projects,
            final AccessContext context, final boolean managesWorkflows)
            throws DataNotFoundException {
        if (workflow.isStandard()
                || managesWorkflows && projects.size() != 1
                || projects.isEmpty() && isCreator(workflow, context)) {
            return;
        }
        AccessGuard.require(highestPermission(projects, context), Permission.READ, ENTITY_NAME,
                workflow.getId());
    }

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
        requireRead(workflow, projects, context, managesWorkflows);
        final UUID id = workflow.getId();
        if (!workflow.isStandard() && projects.size() == 1) {
            AccessGuard.require(highestPermission(projects, context), Permission.WRITE,
                    ENTITY_NAME, id);
            return;
        }
        // who may read an unused workflow may also change it
        if (managesWorkflows || !workflow.isStandard() && projects.isEmpty()) {
            return;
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

    /**
     * Whether the user may attach the workflow to a project.
     *
     * @see #requireAttach(Workflow, Collection, AccessContext, boolean)
     */
    public static boolean isAttachable(final Workflow workflow,
            final Collection<Project> projects, final AccessContext context,
            final boolean managesWorkflows) {
        try {
            requireAttach(workflow, projects, context, managesWorkflows);
            return true;
        } catch (final DataNotFoundException | AccessDeniedException e) {
            return false;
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
