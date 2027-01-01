package com.cycrilabs.vuestra.orchestrator.client.rest.business.query.projects.boundary;

import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import com.cycrilabs.vuestra.acl.ext.dto.AccessDTO;
import com.cycrilabs.vuestra.jax.rs.ext.list.ListRequestParamDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.query.persons.entity.PersonSummaryDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.query.projects.entity.ProjectAttachmentDTO;
import com.cycrilabs.vuestra.projects.api.projects.entity.ProjectDTO;
import com.cycrilabs.vuestra.projects.client.rest.projects.entity.ProjectsRequestParamDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;

@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public interface ProjectsQueryResource {
    @GET
    ListDTO<ProjectDTO> read(@BeanParam @Valid final ProjectsRequestParamDTO requestParams);

    @GET
    @Path("{slug}")
    ProjectDTO read(@PathParam("slug") final String slug);

    @GET
    @Path("{slug}/assignees")
    ListDTO<PersonSummaryDTO> getProjectAssignees(@PathParam("slug") final String slug,
            @BeanParam @Valid final ListRequestParamDTO requestParams);

    /**
     * Owner, visibility and entries of a project; 403 without the permission {@code MANAGE}.
     */
    @GET
    @Path("{slug}/access")
    AccessDTO readAccess(@PathParam("slug") final String slug);

    /**
     * List the attachments of a project, newest first.
     */
    @GET
    @Path("{slug}/attachments")
    ListDTO<ProjectAttachmentDTO> readAttachments(@PathParam("slug") final String slug);

    /**
     * Download an attachment of a project.
     */
    @GET
    @Path("{slug}/attachments/{attachmentId}/download")
    @Produces(MediaType.WILDCARD)
    Response downloadAttachment(@PathParam("slug") final String slug,
            @PathParam("attachmentId") final @NotNull UUID attachmentId);

    /**
     * List the attachments of an issue, newest first.
     */
    @GET
    @Path("{slug}/issues/{businessId}/attachments")
    ListDTO<ProjectAttachmentDTO> readIssueAttachments(@PathParam("slug") final String slug,
            @PathParam("businessId") final String businessId);

    /**
     * Download an attachment of an issue.
     */
    @GET
    @Path("{slug}/issues/{businessId}/attachments/{attachmentId}/download")
    @Produces(MediaType.WILDCARD)
    Response downloadIssueAttachment(@PathParam("slug") final String slug,
            @PathParam("businessId") final String businessId,
            @PathParam("attachmentId") final @NotNull UUID attachmentId);

    @Path("{slug}/issues")
    ProjectIssuesQueryResource projectIssues();

    @Path("{slug}/issues/{businessId}/relationships")
    IssueRelationshipsQueryResource issueRelationships();

    @Path("{slug}/issues/{businessId}/revisions")
    ProjectIssueRevisionsQueryResource projectIssueRevisions();

    @Path("{slug}/issues/{businessId}/comments")
    ProjectIssueCommentsQueryResource projectIssueComments();

    @Path("{slug}/milestones")
    ProjectMilestonesQueryResource projectMilestones();

    @Path("{slug}/kanban-boards")
    ProjectKanbanBoardsQueryResource projectKanbanBoards();

    @Path("{slug}/sprints")
    ProjectSprintsQueryResource projectSprints();

    @Path("issues")
    IssuesQueryResource issues();

    @Path("workflows")
    WorkflowsQueryResource workflows();
}
