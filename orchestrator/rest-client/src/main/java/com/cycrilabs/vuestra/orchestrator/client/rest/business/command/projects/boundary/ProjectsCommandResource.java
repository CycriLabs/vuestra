package com.cycrilabs.vuestra.orchestrator.client.rest.business.command.projects.boundary;

import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import com.cycrilabs.vuestra.acl.ext.dto.AccessDTO;
import com.cycrilabs.vuestra.acl.ext.dto.TransferOwnershipDTO;
import com.cycrilabs.vuestra.acl.ext.dto.UpdateAccessDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.projects.entity.CreateProjectPayloadDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.query.projects.entity.ProjectAttachmentDTO;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.command.projects.entity.UploadProjectAttachmentProcessRequestDTO;
import com.cycrilabs.vuestra.projects.api.projects.entity.UpdateProjectDTO;

@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public interface ProjectsCommandResource {
    @POST
    ProcessResponseDTO<Void> create(
            @NotNull @Valid final ProcessRequestDTO<CreateProjectPayloadDTO> request);

    @POST
    @Path("{slug}")
    ProcessResponseDTO<String> update(@PathParam("slug") final String slug,
            @NotNull @Valid final ProcessRequestDTO<UpdateProjectDTO> request);

    @DELETE
    @Path("{slug}")
    ProcessResponseDTO<String> delete(@PathParam("slug") final String slug);

    /**
     * Replace visibility and entries of a project; 403 without the permission {@code MANAGE}.
     */
    @PUT
    @Path("{slug}/access")
    AccessDTO updateAccess(@PathParam("slug") final String slug,
            @NotNull @Valid final UpdateAccessDTO request);

    /**
     * Transfer the ownership of a project; a person as previous owner keeps a {@code MANAGE}
     * entry, if an organization was the owner the current person gets it instead. 403
     * without the permission {@code MANAGE}.
     */
    @PUT
    @Path("{slug}/access/owner")
    AccessDTO transferOwnership(@PathParam("slug") final String slug,
            @NotNull @Valid final TransferOwnershipDTO request);

    /**
     * Attach a file to a project.
     */
    @POST
    @Path("{slug}/attachments")
    @Consumes(MediaType.MULTIPART_FORM_DATA)
    ProcessResponseDTO<ProjectAttachmentDTO> uploadAttachment(@PathParam("slug") final String slug,
            @NotNull final UploadProjectAttachmentProcessRequestDTO request);

    /**
     * Delete an attachment of a project.
     */
    @DELETE
    @Path("{slug}/attachments/{attachmentId}")
    void deleteAttachment(@PathParam("slug") final String slug,
            @PathParam("attachmentId") @NotNull final UUID attachmentId);

    /**
     * Attach a file to an issue.
     */
    @POST
    @Path("{slug}/issues/{businessId}/attachments")
    @Consumes(MediaType.MULTIPART_FORM_DATA)
    ProcessResponseDTO<ProjectAttachmentDTO> uploadIssueAttachment(
            @PathParam("slug") final String slug,
            @PathParam("businessId") final String businessId,
            @NotNull final UploadProjectAttachmentProcessRequestDTO request);

    /**
     * Delete an attachment of an issue.
     */
    @DELETE
    @Path("{slug}/issues/{businessId}/attachments/{attachmentId}")
    void deleteIssueAttachment(@PathParam("slug") final String slug,
            @PathParam("businessId") final String businessId,
            @PathParam("attachmentId") @NotNull final UUID attachmentId);

    @Path("{slug}/issues")
    ProjectIssuesCommandResource projectIssues();

    @Path("{slug}/issues/{businessId}/relationships")
    IssueRelationshipsCommandResource issueRelationships();

    @Path("{slug}/issues/{issueBid}/comments")
    ProjectIssueCommentsCommandResource projectIssueComments();

    @Path("{slug}/milestones")
    ProjectMilestonesCommandResource projectMilestones();

    @Path("{slug}/kanban-boards")
    ProjectKanbanBoardsCommandResource projectKanbanBoards();

    @Path("{slug}/sprints")
    ProjectSprintsCommandResource projectSprints();

    @Path("issues")
    IssuesCommandResource issues();

    @Path("workflows")
    WorkflowsCommandResource workflows();
}
