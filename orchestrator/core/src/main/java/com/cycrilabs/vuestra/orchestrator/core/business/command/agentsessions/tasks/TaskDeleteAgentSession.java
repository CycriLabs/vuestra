package com.cycrilabs.vuestra.orchestrator.core.business.command.agentsessions.tasks;

import java.util.UUID;

import jakarta.enterprise.context.Dependent;
import jakarta.inject.Named;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.agentsessions.api.sessions.boundary.AgentSessionsService;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessConstants;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.task.ServiceTask;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;
import com.cycrilabs.vuestra.service.api.exception.NoSuchEntityException;

@RequiredArgsConstructor
@Named
@Dependent
public class TaskDeleteAgentSession extends ServiceTask {
    private final AgentSessionsService agentSessionsService;

    @Override
    protected void execute() {
        final UUID id = getVariable(ProcessConstants.ENTITY_ID, UUID.class);
        try {
            agentSessionsService.delete(id);
        } catch (final DataNotFoundException e) {
            // deleted since the access was checked
            throw new NoSuchEntityException(e.getMessage());
        }
    }
}
