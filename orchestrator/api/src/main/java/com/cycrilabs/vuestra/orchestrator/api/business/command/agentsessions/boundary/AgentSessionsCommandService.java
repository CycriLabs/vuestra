package com.cycrilabs.vuestra.orchestrator.api.business.command.agentsessions.boundary;

import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import com.cycrilabs.vuestra.agentsessions.api.sessions.entity.AgentSessionDTO;
import com.cycrilabs.vuestra.agentsessions.api.sessions.entity.StoreAgentSessionDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;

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
}
