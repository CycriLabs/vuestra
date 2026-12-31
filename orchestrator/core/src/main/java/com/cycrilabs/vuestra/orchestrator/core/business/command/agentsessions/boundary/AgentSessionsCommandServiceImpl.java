package com.cycrilabs.vuestra.orchestrator.core.business.command.agentsessions.boundary;

import java.util.Map;
import java.util.UUID;

import jakarta.annotation.security.RolesAllowed;
import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.acl.ext.entity.Permission;
import com.cycrilabs.vuestra.agentsessions.api.permissions.AgentSessionsPermissions;
import com.cycrilabs.vuestra.agentsessions.api.sessions.entity.AgentSessionDTO;
import com.cycrilabs.vuestra.agentsessions.api.sessions.entity.StoreAgentSessionDTO;
import com.cycrilabs.vuestra.bpm.api.processes.boundary.ProcessStarter;
import com.cycrilabs.vuestra.bpm.api.processes.control.ProcessVariableConverter;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessConstants;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.agentsessions.boundary.AgentSessionsCommandService;
import com.cycrilabs.vuestra.orchestrator.core.business.command.agentsessions.control.AgentSessionReferences;
import com.cycrilabs.vuestra.orchestrator.core.business.command.agentsessions.control.DeleteAgentSessionProcess;
import com.cycrilabs.vuestra.orchestrator.core.business.command.agentsessions.control.StoreAgentSessionProcess;
import com.cycrilabs.vuestra.orchestrator.core.business.command.agentsessions.entity.AgentSessionProcessConstants;
import com.cycrilabs.vuestra.orchestrator.core.business.query.agentsessions.control.AgentSessionAccess;

@RequiredArgsConstructor
@RequestScoped
public class AgentSessionsCommandServiceImpl implements AgentSessionsCommandService {
    private final AgentSessionAccess access;
    private final AgentSessionReferences references;
    private final ProcessVariableConverter variableConverter;
    private final ProcessStarter processStarter;

    @RolesAllowed(AgentSessionsPermissions.AGENT_SESSIONS_CREATE)
    @Override
    public ProcessResponseDTO<AgentSessionDTO> store(
            final ProcessRequestDTO<StoreAgentSessionDTO> request) {
        final UUID ownerId = access.context().requirePersonId();
        return processStarter.startProcess(StoreAgentSessionProcess.class, request,
                Map.of(AgentSessionProcessConstants.OWNER_ID, ownerId,
                        AgentSessionProcessConstants.UNREADABLE_REFERENCES,
                        variableConverter.serialize(
                                references.unreadable(request.getData()))));
    }

    @Override
    public ProcessResponseDTO<Void> delete(final UUID id) {
        access.requireSession(id, Permission.MANAGE);
        return processStarter.startProcess(DeleteAgentSessionProcess.class,
                Map.of(ProcessConstants.ENTITY_ID, id));
    }
}
