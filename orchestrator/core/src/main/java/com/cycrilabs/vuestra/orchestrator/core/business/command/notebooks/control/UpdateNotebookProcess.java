package com.cycrilabs.vuestra.orchestrator.core.business.command.notebooks.control;

import java.util.Map;

import jakarta.enterprise.context.RequestScoped;

import com.cycrilabs.vuestra.bpm.api.processes.entity.BpmnProcess;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessConstants;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessInstanceResult;
import com.cycrilabs.vuestra.notes.api.notebooks.entity.NotebookDTO;
import com.cycrilabs.vuestra.notes.api.notebooks.entity.UpdateNotebookDTO;

@RequestScoped
public class UpdateNotebookProcess extends BpmnProcess<UpdateNotebookDTO, NotebookDTO> {
    public static final String BPMN_PROCESS_ID = "update-notebook";

    @Override
    public String getProcessId() {
        return BPMN_PROCESS_ID;
    }

    @Override
    public NotebookDTO createResponseData(final ProcessInstanceResult processResult) {
        final Map<String, Object> variables = processResult.getVariablesAsMap();
        return processVariableConverter.deserialize(variables.get(ProcessConstants.PROCESS_RESULT),
                NotebookDTO.class);
    }
}
