package com.cycrilabs.vuestra.orchestrator.core.business.command.projects.tasks;

import jakarta.enterprise.context.Dependent;
import jakarta.inject.Named;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessConstants;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.task.ServiceTask;
import com.cycrilabs.vuestra.projects.api.workflows.boundary.WorkflowsService;
import com.cycrilabs.vuestra.projects.api.workflows.entity.CreateWorkflowDTO;
import com.cycrilabs.vuestra.projects.api.workflows.entity.WorkflowDTO;

@RequiredArgsConstructor
@Named
@Dependent
public class TaskCreateProjectWorkflow extends ServiceTask {
    private final WorkflowsService workflowsService;

    @Override
    protected void execute() throws Exception {
        final CreateWorkflowDTO payload =
                generalVariableAccessor.getPayload(CreateWorkflowDTO.class);
        final boolean validateOnly = generalVariableAccessor.isValidateOnly();

        payload.setCreator(generalVariableAccessor.getCreator());
        // TODO ExecutionParamDTO.builder()
        //                        .validateOnly(validateOnly)
        //                        .build()
        final WorkflowDTO response = workflowsService.create(payload
        );

        if (!validateOnly) {
            setVariable(ProcessConstants.PROCESS_RESULT, response);
        }
    }
}
