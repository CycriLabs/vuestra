package com.cycrilabs.vuestra.orchestrator.core.business.command.agentsessions.tasks;

import java.util.List;
import java.util.UUID;

import jakarta.enterprise.context.Dependent;
import jakarta.inject.Named;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.agentsessions.api.sessions.boundary.AgentSessionsService;
import com.cycrilabs.vuestra.agentsessions.api.sessions.entity.AgentSessionReferencesDTO;
import com.cycrilabs.vuestra.agentsessions.api.sessions.entity.InvalidAgentSessionException;
import com.cycrilabs.vuestra.agentsessions.api.sessions.entity.StoreAgentSessionDTO;
import com.cycrilabs.vuestra.orchestrator.core.business.command.agentsessions.entity.AgentSessionProcessConstants;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.entity.ProcessValidationError;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.task.ServiceTask;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;
import com.cycrilabs.vuestra.service.api.exception.NoSuchEntityException;
import com.cycrilabs.vuestra.validation.mapper.APIErrorDetailDTO;

@RequiredArgsConstructor
@Named
@Dependent
public class TaskStoreAgentSession extends ServiceTask {
    private final AgentSessionsService agentSessionsService;

    @Override
    protected void execute() {
        final StoreAgentSessionDTO payload =
                generalVariableAccessor.getPayload(StoreAgentSessionDTO.class);
        if (generalVariableAccessor.isValidateOnly()) {
            validate(payload);
            return;
        }
        final UUID ownerId = getVariable(AgentSessionProcessConstants.OWNER_ID, UUID.class);
        final AgentSessionReferencesDTO unreadable =
                getVariable(AgentSessionProcessConstants.UNREADABLE_REFERENCES,
                        AgentSessionReferencesDTO.class);
        try {
            generalVariableAccessor.setProcessResult(agentSessionsService.store(payload, ownerId,
                    generalVariableAccessor.getCreator(), unreadable));
        } catch (final DataNotFoundException e) {
            // passed on as 404; the executing task has no error boundary event
            throw new NoSuchEntityException(e.getMessage());
        }
    }

    private void validate(final StoreAgentSessionDTO payload) {
        final List<APIErrorDetailDTO> violations = beanValidationService.validate(payload);
        if (!violations.isEmpty()) {
            throw new ProcessValidationError(violations);
        }
        try {
            agentSessionsService.validate(payload);
        } catch (final InvalidAgentSessionException e) {
            throw new ProcessValidationError(e.getDetails());
        }
    }
}
