package com.cycrilabs.vuestra.orchestrator.api.business.command.agentsessions.boundary;

import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import com.cycrilabs.vuestra.acl.ext.dto.AccessDTO;
import com.cycrilabs.vuestra.acl.ext.dto.TransferOwnershipDTO;
import com.cycrilabs.vuestra.acl.ext.dto.UpdateAccessDTO;
import com.cycrilabs.vuestra.agentsessions.api.sessions.entity.AgentSessionDTO;
import com.cycrilabs.vuestra.agentsessions.api.sessions.entity.StoreAgentSessionDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;
import com.cycrilabs.vuestra.service.api.exception.DuplicateEntityKeyException;

public interface AgentSessionsCommandService {
    /**
     * Create the current person's session with the external ID, or replace its metadata and links
     * if there is one.
     *
     * @return the stored session
     */
    ProcessResponseDTO<AgentSessionDTO> store(
            @NotNull @Valid final ProcessRequestDTO<StoreAgentSessionDTO> request);

    /**
     * Delete a session for good; requires {@code MANAGE}.
     */
    ProcessResponseDTO<Void> delete(final UUID id);

    /**
     * Replace visibility and entries of a session; requires {@code MANAGE}.
     *
     * @return the saved access, with names
     */
    AccessDTO updateAccess(final UUID id, @NotNull @Valid final UpdateAccessDTO request)
            throws DataNotFoundException;

    /**
     * Transfer the ownership of a session to the current person, one of the person's active
     * organizations or another person; requires {@code MANAGE}, which a person as
     * previous owner keeps; if an organization was the owner, the current person keeps it instead.
     *
     * @return the saved access, with names
     * @throws DuplicateEntityKeyException
     *         if the new owner already has a session with the same external ID
     */
    AccessDTO transferOwnership(final UUID id,
            @NotNull @Valid final TransferOwnershipDTO request)
            throws DataNotFoundException, DuplicateEntityKeyException;
}
