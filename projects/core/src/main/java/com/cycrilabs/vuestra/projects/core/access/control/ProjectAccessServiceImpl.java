package com.cycrilabs.vuestra.projects.core.access.control;

import java.text.MessageFormat;
import java.util.Collection;
import java.util.Set;
import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;
import jakarta.transaction.Transactional;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.acl.ext.context.AccessContext;
import com.cycrilabs.vuestra.acl.ext.control.AccessGuard;
import com.cycrilabs.vuestra.acl.ext.entity.Permission;
import com.cycrilabs.vuestra.projects.api.access.boundary.ProjectAccessService;
import com.cycrilabs.vuestra.projects.core.issues.boundary.IssuesRepository;
import com.cycrilabs.vuestra.projects.core.issues.entity.Issue;
import com.cycrilabs.vuestra.projects.core.milestones.boundary.MilestoneRepository;
import com.cycrilabs.vuestra.projects.core.projects.boundary.ProjectsRepository;
import com.cycrilabs.vuestra.projects.core.projects.entity.Project;
import com.cycrilabs.vuestra.service.api.exception.AccessDeniedException;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@Transactional(dontRollbackOn = { DataNotFoundException.class, AccessDeniedException.class })
@RequestScoped
public class ProjectAccessServiceImpl implements ProjectAccessService {
    private final ProjectsRepository projectsRepository;
    private final IssuesRepository issuesRepository;
    private final MilestoneRepository milestoneRepository;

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
    public Set<UUID> filterIssues(final Collection<UUID> issueIds, final AccessContext context,
            final Permission required) {
        return issuesRepository.findAccessibleIds(issueIds, context, required);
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
