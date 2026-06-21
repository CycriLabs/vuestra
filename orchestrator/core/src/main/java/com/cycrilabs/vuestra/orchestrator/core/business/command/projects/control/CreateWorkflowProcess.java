package com.cycrilabs.vuestra.orchestrator.core.business.command.projects.control;

import java.util.Map;

import jakarta.enterprise.context.RequestScoped;

import com.cycrilabs.vuestra.bpm.api.processes.entity.BpmnProcess;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessConstants;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessInstanceResult;
import com.cycrilabs.vuestra.projects.api.workflows.entity.CreateWorkflowDTO;
import com.cycrilabs.vuestra.projects.api.workflows.entity.WorkflowDTO;

@RequestScoped
public class CreateWorkflowProcess extends BpmnProcess<CreateWorkflowDTO, WorkflowDTO> {
    public static final String BPMN_PROCESS_ID = "create-project-workflow";

    @Override
    public String getProcessId() {
        return BPMN_PROCESS_ID;
    }

    @Override
    public WorkflowDTO createResponseData(final ProcessInstanceResult processResult) {
        final Map<String, Object> variables = processResult.getVariablesAsMap();
        return processVariableConverter.deserialize(variables.get(ProcessConstants.PROCESS_RESULT),
                WorkflowDTO.class);
    }
}
