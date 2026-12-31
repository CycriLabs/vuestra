package com.cycrilabs.vuestra.orchestrator.core.business.command.projects.tasks;

import java.util.UUID;

import jakarta.enterprise.context.Dependent;
import jakarta.inject.Named;
import jakarta.ws.rs.core.Response;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessConstants;
import com.cycrilabs.vuestra.orchestrator.core.business.command.shared.entity.SharedProcessConstants;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.task.ServiceTask;
import com.cycrilabs.vuestra.projects.api.workflows.boundary.WorkflowsService;
import com.cycrilabs.vuestra.projects.api.workflows.entity.InvalidWorkflowException;
import com.cycrilabs.vuestra.projects.api.workflows.entity.UpdateWorkflowDTO;

@RequiredArgsConstructor
@Named
@Dependent
public class TaskUpdateProjectWorkflow extends ServiceTask {
    private final WorkflowsService workflowsService;

    @Override
    protected void execute() throws Exception {
        final boolean validateOnly = generalVariableAccessor.isValidateOnly();
        final UUID id = getVariable(SharedProcessConstants.SYSTEM_IDENTIFIER, UUID.class);
        final UpdateWorkflowDTO payload =
                generalVariableAccessor.getPayload(UpdateWorkflowDTO.class);

        if (!validateOnly) {
            try {
                workflowsService.update(id, payload);
                // TODO adapt results
                setVariable(ProcessConstants.PROCESS_RESULT,
                        Integer.valueOf(Response.Status.OK.getStatusCode()));
            } catch (final InvalidWorkflowException e) {
                // answered by the resource
                throw e;
            } catch (final Exception e) {
                setVariable(ProcessConstants.PROCESS_RESULT,
                        Integer.valueOf(Response.Status.BAD_REQUEST.getStatusCode()));
            }
        }
    }
}
