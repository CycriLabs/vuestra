package com.cycrilabs.vuestra.orchestrator.web.business.command.projects.boundary;

import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;
import jakarta.ws.rs.NotFoundException;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.acl.ext.dto.AccessDTO;
import com.cycrilabs.vuestra.acl.ext.dto.TransferOwnershipDTO;
import com.cycrilabs.vuestra.acl.ext.dto.UpdateAccessDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.projects.boundary.ProjectsCommandService;
import com.cycrilabs.vuestra.orchestrator.api.business.command.projects.entity.CreateProjectPayloadDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.query.projects.entity.ProjectAttachmentDTO;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.command.projects.boundary.IssueRelationshipsCommandResource;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.command.projects.boundary.IssuesCommandResource;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.command.projects.boundary.ProjectIssueCommentsCommandResource;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.command.projects.boundary.ProjectIssuesCommandResource;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.command.projects.boundary.ProjectKanbanBoardsCommandResource;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.command.projects.boundary.ProjectMilestonesCommandResource;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.command.projects.boundary.ProjectSprintsCommandResource;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.command.projects.boundary.ProjectsCommandResource;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.command.projects.boundary.WorkflowsCommandResource;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.command.projects.entity.UploadProjectAttachmentProcessRequestDTO;
import com.cycrilabs.vuestra.orchestrator.web.business.command.access.boundary.AccessErrors;
import com.cycrilabs.vuestra.orchestrator.web.infrastructure.UploadedFiles;
import com.cycrilabs.vuestra.projects.api.projects.entity.UpdateProjectDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@RequestScoped
public class ProjectsCommandResourceImpl implements ProjectsCommandResource {
    private final ProjectIssuesCommandResource projectIssuesResource;
    private final ProjectIssueCommentsCommandResource projectIssueCommentsResource;
    private final ProjectMilestonesCommandResource projectMilestoneCommentsResource;
    private final ProjectKanbanBoardsCommandResource projectKanbanBoardsResource;
    private final ProjectSprintsCommandResource projectSprintsResource;
    private final IssuesCommandResource issuesResource;
    private final IssueRelationshipsCommandResource issueRelationshipsResource;
    private final WorkflowsCommandResource workflowsCommandResource;
    private final ProjectsCommandService service;

    @Override
    public ProcessResponseDTO<Void> create(
            final ProcessRequestDTO<CreateProjectPayloadDTO> request) {
        return service.create(request);
    }

    @Override
    public ProcessResponseDTO<String> update(final String slug,
            final ProcessRequestDTO<UpdateProjectDTO> request) {
        return service.update(slug, request);
    }

    @Override
    public ProcessResponseDTO<String> delete(final String slug) {
        return service.delete(slug);
    }

    @Override
    public AccessDTO updateAccess(final String slug, final UpdateAccessDTO request) {
        return AccessErrors.answer(() -> service.updateAccess(slug, request));
    }

    @Override
    public AccessDTO transferOwnership(final String slug, final TransferOwnershipDTO request) {
        return AccessErrors.answer(() -> service.transferOwnership(slug, request));
    }

    @Override
    public ProcessResponseDTO<ProjectAttachmentDTO> uploadAttachment(final String slug,
            final UploadProjectAttachmentProcessRequestDTO payload) {
        try {
            return service.uploadAttachment(slug, toRequest(payload));
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e);
        }
    }

    @Override
    public void deleteAttachment(final String slug, final UUID attachmentId) {
        try {
            service.deleteAttachment(slug, attachmentId);
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e);
        }
    }

    @Override
    public ProcessResponseDTO<ProjectAttachmentDTO> uploadIssueAttachment(final String slug,
            final String businessId, final UploadProjectAttachmentProcessRequestDTO payload) {
        try {
            return service.uploadIssueAttachment(slug, businessId, toRequest(payload));
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e);
        }
    }

    @Override
    public void deleteIssueAttachment(final String slug, final String businessId,
            final UUID attachmentId) {
        try {
            service.deleteIssueAttachment(slug, businessId, attachmentId);
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e);
        }
    }

    private static com.cycrilabs.vuestra.orchestrator.api.business.command.projects.entity.UploadProjectAttachmentProcessRequestDTO toRequest(
            final UploadProjectAttachmentProcessRequestDTO payload) {
        final var request =
                new com.cycrilabs.vuestra.orchestrator.api.business.command.projects.entity.UploadProjectAttachmentProcessRequestDTO();
        request.setFile(UploadedFiles.of(payload.getFile()));
        request.setPayload(payload.getPayload());
        return request;
    }

    @Override
    public ProjectIssuesCommandResource projectIssues() {
        return projectIssuesResource;
    }

    @Override
    public IssueRelationshipsCommandResource issueRelationships() {
        return issueRelationshipsResource;
    }

    @Override
    public ProjectIssueCommentsCommandResource projectIssueComments() {
        return projectIssueCommentsResource;
    }

    @Override
    public ProjectMilestonesCommandResource projectMilestones() {
        return projectMilestoneCommentsResource;
    }

    @Override
    public ProjectKanbanBoardsCommandResource projectKanbanBoards() {
        return projectKanbanBoardsResource;
    }

    @Override
    public ProjectSprintsCommandResource projectSprints() {
        return projectSprintsResource;
    }

    @Override
    public IssuesCommandResource issues() {
        return issuesResource;
    }

    @Override
    public WorkflowsCommandResource workflows() {
        return workflowsCommandResource;
    }
}
