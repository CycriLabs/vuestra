package com.cycrilabs.vuestra.projects.core.access.control;

import java.text.MessageFormat;
import java.util.Collection;
import java.util.Set;
import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;
import jakarta.transaction.Transactional;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.acl.ext.context.AccessContext;
import com.cycrilabs.vuestra.acl.ext.control.AccessEvaluator;
import com.cycrilabs.vuestra.acl.ext.control.AccessGuard;
import com.cycrilabs.vuestra.acl.ext.control.AclEntries;
import com.cycrilabs.vuestra.acl.ext.control.OwnershipTransfer;
import com.cycrilabs.vuestra.acl.ext.dto.AccessDTO;
import com.cycrilabs.vuestra.acl.ext.dto.GrantDTO;
import com.cycrilabs.vuestra.acl.ext.dto.TransferOwnershipDTO;
import com.cycrilabs.vuestra.acl.ext.dto.UpdateAccessDTO;
import com.cycrilabs.vuestra.acl.ext.entity.Ownership;
import com.cycrilabs.vuestra.acl.ext.entity.Permission;
import com.cycrilabs.vuestra.acl.ext.entity.Principal;
import com.cycrilabs.vuestra.projects.api.access.boundary.ProjectAccessService;
import com.cycrilabs.vuestra.projects.core.issues.boundary.IssuesRepository;
import com.cycrilabs.vuestra.projects.core.issues.entity.Issue;
import com.cycrilabs.vuestra.projects.core.milestones.boundary.MilestoneRepository;
import com.cycrilabs.vuestra.projects.core.projects.boundary.ProjectsRepository;
import com.cycrilabs.vuestra.projects.core.projects.entity.Project;
import com.cycrilabs.vuestra.projects.core.workflows.boundary.WorkflowsRepository;
import com.cycrilabs.vuestra.projects.core.workflows.entity.Workflow;
import com.cycrilabs.vuestra.service.api.exception.AccessDeniedException;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@Transactional(dontRollbackOn = { DataNotFoundException.class, AccessDeniedException.class })
@RequestScoped
public class ProjectAccessServiceImpl implements ProjectAccessService {
    private final ProjectsRepository projectsRepository;
    private final IssuesRepository issuesRepository;
    private final MilestoneRepository milestoneRepository;
    private final WorkflowsRepository workflowsRepository;

    @Override
    public Permission requireProject(final String slug, final AccessContext context,
            final Permission required) throws DataNotFoundException {
        return require(projectsRepository.findBySlug(slug), context, required, "Project", slug);
    }

    @Override
    public Permission requireIssue(final UUID issueId, final AccessContext context,
            final Permission required) throws DataNotFoundException {
        final Issue issue = issuesRepository.findById(issueId);
        return require(issue.getProject(), context, required, "Issue", issueId);
    }

    @Override
    public Permission requireMilestone(final UUID milestoneId, final AccessContext context,
            final Permission required) throws DataNotFoundException {
        return require(milestoneRepository.findById(milestoneId).getProject(), context, required,
                "Milestone", milestoneId);
    }

    @Override
    public void requireWorkflow(final UUID workflowId, final AccessContext context,
            final boolean managesWorkflows) throws DataNotFoundException {
        final Workflow workflow = workflowsRepository.findById(workflowId);
        WorkflowAccessRules.requireChange(workflow, projectsRepository.findAllByWorkflow(workflow),
                context, managesWorkflows);
    }

    @Override
    public void requireAttachableWorkflow(final UUID workflowId, final String slug,
            final AccessContext context, final boolean managesWorkflows)
            throws DataNotFoundException {
        if (slug != null && workflowId.equals(projectsRepository.findBySlug(slug)
                .getWorkflowId())) {
            return;
        }
        final Workflow workflow = workflowsRepository.findById(workflowId);
        WorkflowAccessRules.requireAttach(workflow, projectsRepository.findAllByWorkflow(workflow),
                context, managesWorkflows);
    }

    @Override
    public Set<String> filterProjects(final Collection<String> slugs, final AccessContext context,
            final Permission required) {
        return projectsRepository.findAccessibleSlugs(slugs, context, required);
    }

    @Override
    public Set<UUID> filterIssues(final Collection<UUID> issueIds, final AccessContext context,
            final Permission required) {
        return issuesRepository.findAccessibleIds(issueIds, context, required);
    }

    @Override
    public AccessDTO readAccess(final String slug, final AccessContext context)
            throws DataNotFoundException {
        return toDTO(requireManaged(slug, context), context);
    }

    @Override
    public AccessDTO updateAccess(final String slug, final UpdateAccessDTO access,
            final AccessContext context) throws DataNotFoundException {
        final Project project = requireManaged(slug, context);
        AclEntries.replace(project.getAclEntries(),
                access.getEntries().stream().map(GrantDTO::toGrant).toList(), context,
                project::addAclEntry);
        project.setVisibility(access.getVisibility());
        return toDTO(project, context);
    }

    @Override
    public AccessDTO transferOwnership(final String slug, final TransferOwnershipDTO transfer,
            final AccessContext context) throws DataNotFoundException {
        final Project project = requireManaged(slug, context);
        transfer(project, transfer.toPrincipal(), context);
        return toDTO(project, context);
    }

    /**
     * Make the target the owner of the project the user manages, with the entry of
     * {@link OwnershipTransfer}.
     */
    static void transfer(final Project project, final Principal target,
            final AccessContext context) throws DataNotFoundException {
        final Ownership ownership = project.getOwnership();
        final Principal owner = ownership == null ? null : ownership.owner();
        OwnershipTransfer.transfer(owner, Permission.MANAGE, target, context)
                .ifPresent(grant -> AclEntries.put(project.getAclEntries(), grant,
                        project::addAclEntry));
        if (!target.equals(owner)) {
            project.setOwnership(new Ownership(target));
        }
    }

    private Project requireManaged(final String slug, final AccessContext context)
            throws DataNotFoundException {
        final Project project = projectsRepository.findBySlug(slug);
        require(project, context, Permission.MANAGE, "Project", slug);
        return project;
    }

    private static AccessDTO toDTO(final Project project, final AccessContext context) {
        return AccessDTO.of(project, project.getAclEntries(),
                AccessEvaluator.effective(project, project.getAclEntries(), context)
                        .orElse(null));
    }

    private static Permission require(final Project project, final AccessContext context,
            final Permission required, final String entityName, final Object id)
            throws DataNotFoundException {
        if (project.isDeleted()) {
            throw new DataNotFoundException(
                    MessageFormat.format("{0} \"{1}\" not found.", entityName, id));
        }
        return AccessGuard.require(project, project.getAclEntries(), context, required,
                entityName, id);
    }
}
