package com.cycrilabs.vuestra.orchestrator.client.rest.business.command.agentsessions.boundary;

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
import com.cycrilabs.vuestra.agentsessions.api.files.entity.AgentSessionFileDTO;
import com.cycrilabs.vuestra.agentsessions.api.sessions.entity.AgentSessionDTO;
import com.cycrilabs.vuestra.agentsessions.api.sessions.entity.StoreAgentSessionDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.command.agentsessions.entity.UploadAgentSessionFilesRequestDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;

@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public interface AgentSessionsCommandResource {
    /**
     * Store a session of the current person. If the person already has a session with the external
     * ID, its metadata and links are replaced completely; its owner, visibility and ACL entries
     * stay. So an upload can be repeated. 404 if the project or a linked Vuestra issue is new to
     * the session and does not exist or is not readable.
     */
    @POST
    ProcessResponseDTO<AgentSessionDTO> store(
            @NotNull @Valid final ProcessRequestDTO<StoreAgentSessionDTO> request);

    /**
     * Delete a session with its files for good; 403 without the permission {@code MANAGE}.
     */
    @DELETE
    @Path("{id}")
    ProcessResponseDTO<Void> delete(@PathParam("id") final UUID id);

    /**
     * Replace all files of a session in one step; if it fails, the previous files stay. The
     * contents are stored as they are, clients may compress them before the upload. 400 without
     * files, if the numbers of descriptions and contents differ, or for an invalid or duplicate
     * name, an invalid MIME type or a wrong hash; 403 without the permission {@code WRITE}; 413 if
     * the files exceed 100 MB together.
     */
    @PUT
    @Path("{id}/files")
    @Consumes(MediaType.MULTIPART_FORM_DATA)
    ProcessResponseDTO<ListDTO<AgentSessionFileDTO>> replaceFiles(@PathParam("id") final UUID id,
            @NotNull final UploadAgentSessionFilesRequestDTO request);

    /**
     * Link a session to a Vuestra issue, without a request body; 204 also if it is linked already.
     * All other links and the metadata stay. 403 without the permission {@code WRITE} on the
     * session, 404 if the session or the issue does not exist or is not readable.
     */
    @PUT
    @Path("{id}/issues/{issueId}")
    void linkIssue(@PathParam("id") final UUID id, @PathParam("issueId") final UUID issueId);

    /**
     * Remove the link of a session to a Vuestra issue; 204 also if there is no such link. Answers
     * like {@link #linkIssue}, except that with the permission {@code MANAGE} on the session the
     * issue may be deleted or not readable.
     */
    @DELETE
    @Path("{id}/issues/{issueId}")
    void unlinkIssue(@PathParam("id") final UUID id, @PathParam("issueId") final UUID issueId);

    /**
     * Replace visibility and entries of a session; 403 without the permission {@code MANAGE}.
     */
    @PUT
    @Path("{id}/access")
    AccessDTO updateAccess(@PathParam("id") final UUID id,
            @NotNull @Valid final UpdateAccessDTO request);

    /**
     * Transfer the ownership of a session; a person as previous owner keeps a {@code MANAGE}
     * entry, if an organization was the owner the current person gets it instead. 403
     * without the permission {@code MANAGE}, 409 if the new owner already has a session with the
     * same external ID.
     */
    @PUT
    @Path("{id}/access/owner")
    AccessDTO transferOwnership(@PathParam("id") final UUID id,
            @NotNull @Valid final TransferOwnershipDTO request);
}
