package com.cycrilabs.vuestra.orchestrator.web.business.command.agentsessions.boundary;

import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.acl.ext.dto.AccessDTO;
import com.cycrilabs.vuestra.acl.ext.dto.TransferOwnershipDTO;
import com.cycrilabs.vuestra.acl.ext.dto.UpdateAccessDTO;
import com.cycrilabs.vuestra.agentsessions.api.sessions.entity.AgentSessionDTO;
import com.cycrilabs.vuestra.agentsessions.api.sessions.entity.StoreAgentSessionDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.agentsessions.boundary.AgentSessionsCommandService;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.command.agentsessions.boundary.AgentSessionsCommandResource;
import com.cycrilabs.vuestra.orchestrator.web.business.command.access.boundary.AccessErrors;

@RequiredArgsConstructor
@RequestScoped
public class AgentSessionsCommandResourceImpl implements AgentSessionsCommandResource {
    private final AgentSessionsCommandService service;

    @Override
    public ProcessResponseDTO<AgentSessionDTO> store(
            final ProcessRequestDTO<StoreAgentSessionDTO> request) {
        return service.store(request);
    }

    @Override
    public ProcessResponseDTO<Void> delete(final UUID id) {
        return service.delete(id);
    }

    @Override
    public AccessDTO updateAccess(final UUID id, final UpdateAccessDTO request) {
        return AccessErrors.answer(() -> service.updateAccess(id, request));
    }

    @Override
    public AccessDTO transferOwnership(final UUID id, final TransferOwnershipDTO request) {
        return AccessErrors.answer(() -> service.transferOwnership(id, request));
    }
}
