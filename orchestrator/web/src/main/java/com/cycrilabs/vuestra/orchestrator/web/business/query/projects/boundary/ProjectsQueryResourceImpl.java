package com.cycrilabs.vuestra.orchestrator.web.business.query.projects.boundary;

import java.io.OutputStream;
import java.util.UUID;
import java.util.stream.Collectors;

import jakarta.enterprise.context.RequestScoped;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.StreamingOutput;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.jax.rs.ext.list.ListRequestParamDTO;
import com.cycrilabs.vuestra.jax.rs.ext.list.ListRequestParamMapper;
import com.cycrilabs.vuestra.orchestrator.api.business.query.projects.boundary.ProjectsQueryService;
import com.cycrilabs.vuestra.orchestrator.api.business.query.projects.entity.ProjectAttachmentDTO;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.query.projects.boundary.IssueRelationshipsQueryResource;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.query.projects.boundary.IssuesQueryResource;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.query.projects.boundary.ProjectIssueCommentsQueryResource;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.query.projects.boundary.ProjectIssueRevisionsQueryResource;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.query.projects.boundary.ProjectIssuesQueryResource;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.query.projects.boundary.ProjectKanbanBoardsQueryResource;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.query.projects.boundary.ProjectMilestonesQueryResource;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.query.projects.boundary.ProjectSprintsQueryResource;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.query.projects.boundary.ProjectsQueryResource;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.query.projects.boundary.WorkflowsQueryResource;
import com.cycrilabs.vuestra.orchestrator.web.infrastructure.ContentDispositions;
import com.cycrilabs.vuestra.persons.api.persons.boundary.PersonsService;
import com.cycrilabs.vuestra.persons.api.persons.entity.PersonDTO;
import com.cycrilabs.vuestra.persons.api.persons.entity.PersonsRequestDTO;
import com.cycrilabs.vuestra.projects.api.projects.boundary.ProjectsService;
import com.cycrilabs.vuestra.projects.api.projects.entity.ProjectDTO;
import com.cycrilabs.vuestra.projects.api.projects.entity.ProjectsRequestDTO;
import com.cycrilabs.vuestra.projects.client.rest.projects.entity.ProjectsRequestParamDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@RequestScoped
public class ProjectsQueryResourceImpl implements ProjectsQueryResource {
    private final ProjectIssuesQueryResource projectIssuesResource;
    private final IssueRelationshipsQueryResource issueRelationshipsResource;
    private final ProjectIssueRevisionsQueryResource projectIssueRevisionsResource;
    private final ProjectIssueCommentsQueryResource projectIssueCommentsResource;
    private final ProjectMilestonesQueryResource projectMilestonesResource;
    private final ProjectKanbanBoardsQueryResource projectKanbanBoardsResource;
    private final ProjectSprintsQueryResource projectSprintsResource;
    private final IssuesQueryResource issuesResource;
    private final WorkflowsQueryResource workflowsResource;

    private final ProjectsService projectsService;
    private final PersonsService personsService;
    private final ProjectsQueryService service;

    @Override
    public ListDTO<ProjectDTO> read(final ProjectsRequestParamDTO requestParams) {
        return projectsService.read(
                ListRequestParamMapper.apply(ProjectsRequestDTO.builder(), requestParams)
                        .title(requestParams.getTitle())
                        .states(requestParams.getStates())
                        .types(requestParams.getTypes())
                        .build());
    }

    @Override
    public ProjectDTO read(final String slug) {
        try {
            return projectsService.read(slug);
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e);
        }
    }

    @Override
    public ListDTO<PersonDTO> getProjectAssignees(final String slug,
            final ListRequestParamDTO requestParams) {
        try {
            final ListDTO<String> projectAssignees =
                    projectsService.getProjectAssignees(slug,
                            ListRequestParamMapper.toPageRequest(requestParams));
            if (projectAssignees.getData().isEmpty()) {
                return new ListDTO<>();
            }
            return personsService.read(ListRequestParamMapper.apply(
                            PersonsRequestDTO.builder(), requestParams)
                    .personsIds(projectAssignees.getData().stream()
                            .map(UUID::fromString)
                            .collect(Collectors.toSet()))
                    .build()
            );
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e);
        }
    }

    @Override
    public ListDTO<ProjectAttachmentDTO> readAttachments(final String slug) {
        try {
            return service.readAttachments(slug);
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e);
        }
    }

    @Override
    public Response downloadAttachment(final String slug, final UUID attachmentId) {
        final ProjectAttachmentDTO attachment;
        try {
            attachment = service.readAttachment(slug, attachmentId);
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e);
        }

        return download(attachment, outputStream ->
                service.writeAttachment(slug, attachmentId, outputStream));
    }

    @Override
    public ListDTO<ProjectAttachmentDTO> readIssueAttachments(final String slug,
            final String businessId) {
        try {
            return service.readIssueAttachments(slug, businessId);
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e);
        }
    }

    @Override
    public Response downloadIssueAttachment(final String slug, final String businessId,
            final UUID attachmentId) {
        final ProjectAttachmentDTO attachment;
        try {
            attachment = service.readIssueAttachment(slug, businessId, attachmentId);
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e);
        }
        return download(attachment, outputStream ->
                service.writeIssueAttachment(slug, businessId, attachmentId, outputStream));
    }

    private static Response download(final ProjectAttachmentDTO attachment,
            final AttachmentWriter writer) {
        final StreamingOutput streamingOutput = outputStream -> {
            try {
                writer.write(outputStream);
            } catch (final DataNotFoundException e) {
                throw new NotFoundException(e);
            }
        };
        final String mimeType =
                attachment.getMimeType() == null || attachment.getMimeType().isBlank()
                ? MediaType.APPLICATION_OCTET_STREAM
                : attachment.getMimeType();
        return Response.ok(streamingOutput, mimeType)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDispositions.inline(attachment.getOriginalName()))
                .build();
    }

    @FunctionalInterface
    private interface AttachmentWriter {
        void write(OutputStream outputStream) throws DataNotFoundException;
    }

    @Override
    public ProjectIssuesQueryResource projectIssues() {
        return projectIssuesResource;
    }

    @Override
    public IssueRelationshipsQueryResource issueRelationships() {
        return issueRelationshipsResource;
    }

    @Override
    public ProjectIssueRevisionsQueryResource projectIssueRevisions() {
        return projectIssueRevisionsResource;
    }

    @Override
    public ProjectIssueCommentsQueryResource projectIssueComments() {
        return projectIssueCommentsResource;
    }

    @Override
    public ProjectMilestonesQueryResource projectMilestones() {
        return projectMilestonesResource;
    }

    @Override
    public ProjectKanbanBoardsQueryResource projectKanbanBoards() {
        return projectKanbanBoardsResource;
    }

    @Override
    public ProjectSprintsQueryResource projectSprints() {
        return projectSprintsResource;
    }

    @Override
    public IssuesQueryResource issues() {
        return issuesResource;
    }

    @Override
    public WorkflowsQueryResource workflows() {
        return workflowsResource;
    }
}
