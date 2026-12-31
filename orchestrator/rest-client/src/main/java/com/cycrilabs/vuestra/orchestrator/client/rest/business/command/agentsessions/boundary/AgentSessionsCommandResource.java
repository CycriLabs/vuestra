package com.cycrilabs.vuestra.orchestrator.client.rest.business.command.agentsessions.boundary;

import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import com.cycrilabs.vuestra.agentsessions.api.sessions.entity.AgentSessionDTO;
import com.cycrilabs.vuestra.agentsessions.api.sessions.entity.StoreAgentSessionDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;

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
     * Delete a session for good; 403 without the permission {@code MANAGE}.
     */
    @DELETE
    @Path("{id}")
    ProcessResponseDTO<Void> delete(@PathParam("id") final UUID id);
}
