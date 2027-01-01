package com.cycrilabs.vuestra.orchestrator.core.business.query.projects.boundary;

import java.io.OutputStream;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.acl.ext.dto.AccessDTO;
import com.cycrilabs.vuestra.acl.ext.entity.Permission;
import com.cycrilabs.vuestra.orchestrator.api.business.query.persons.entity.PersonSummaryDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.query.projects.boundary.ProjectsQueryService;
import com.cycrilabs.vuestra.orchestrator.api.business.query.projects.entity.ProjectAttachmentDTO;
import com.cycrilabs.vuestra.orchestrator.core.business.query.persons.control.PersonSummaries;
import com.cycrilabs.vuestra.orchestrator.core.business.query.projects.control.ProjectAccess;
import com.cycrilabs.vuestra.orchestrator.core.business.query.projects.control.ProjectAttachmentOwner;
import com.cycrilabs.vuestra.orchestrator.core.business.query.projects.control.ProjectAttachmentsController;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.access.Principals;
import com.cycrilabs.vuestra.projects.api.access.boundary.ProjectAccessService;
import com.cycrilabs.vuestra.projects.api.projects.boundary.ProjectsService;
import com.cycrilabs.vuestra.projects.api.projects.entity.ProjectDTO;
import com.cycrilabs.vuestra.projects.api.projects.entity.ProjectsRequestDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.common.PageRequestDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@RequestScoped
public class ProjectsQueryServiceImpl implements ProjectsQueryService {
    private final ProjectAccess projectAccess;
    private final ProjectAccessService projectAccessService;
    private final Principals principals;
    private final ProjectsService projectsService;
    private final PersonSummaries personSummaries;
    private final ProjectAttachmentsController attachmentsController;

    @Override
    public ListDTO<ProjectDTO> read(final ProjectsRequestDTO requestParams) {
        return projectsService.read(requestParams, projectAccess.context());
    }

    @Override
    public ProjectDTO read(final String slug) throws DataNotFoundException {
        return projectsService.read(slug, projectAccess.context());
    }

    /**
     * Reads all assignees of the project, as only the persons know the names to order them by.
     */
    @Override
    public ListDTO<PersonSummaryDTO> getProjectAssignees(final String slug,
            final PageRequestDTO requestParams)
            throws DataNotFoundException {
        projectAccess.requireProject(slug, Permission.READ);
        final Set<UUID> assignees = projectsService.getProjectAssignees(slug,
                        PageRequestDTO.builder().top(Integer.MAX_VALUE).build()).getData()
                .stream()
                .map(UUID::fromString)
                .collect(Collectors.toSet());
        return personSummaries.read(assignees, requestParams);
    }

    @Override
    public ListDTO<ProjectAttachmentDTO> readAttachments(final String slug)
            throws DataNotFoundException {
        return attachmentsController.list(ProjectAttachmentOwner.project(slug));
    }

    @Override
    public ProjectAttachmentDTO readAttachment(final String slug, final UUID attachmentId)
            throws DataNotFoundException {
        return attachmentsController.read(ProjectAttachmentOwner.project(slug), attachmentId);
    }

    @Override
    public void writeAttachment(final String slug, final UUID attachmentId,
            final OutputStream outputStream) throws DataNotFoundException {
        attachmentsController.stream(ProjectAttachmentOwner.project(slug), attachmentId,
                outputStream);
    }

    @Override
    public ListDTO<ProjectAttachmentDTO> readIssueAttachments(final String slug,
            final String businessId) throws DataNotFoundException {
        return attachmentsController.list(ProjectAttachmentOwner.issue(slug, businessId));
    }

    @Override
    public ProjectAttachmentDTO readIssueAttachment(final String slug, final String businessId,
            final UUID attachmentId) throws DataNotFoundException {
        return attachmentsController.read(ProjectAttachmentOwner.issue(slug, businessId),
                attachmentId);
    }

    @Override
    public void writeIssueAttachment(final String slug, final String businessId,
            final UUID attachmentId, final OutputStream outputStream)
            throws DataNotFoundException {
        attachmentsController.stream(ProjectAttachmentOwner.issue(slug, businessId),
                attachmentId, outputStream);
    }

    @Override
    public AccessDTO readAccess(final String slug) throws DataNotFoundException {
        return principals.resolve(projectAccessService.readAccess(slug, projectAccess.context()));
    }
}
