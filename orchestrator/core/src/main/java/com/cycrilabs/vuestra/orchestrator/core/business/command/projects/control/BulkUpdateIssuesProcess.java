package com.cycrilabs.vuestra.orchestrator.core.business.command.projects.control;

import java.util.Map;

import jakarta.enterprise.context.RequestScoped;

import com.cycrilabs.vuestra.bpm.api.processes.entity.BpmnProcess;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessConstants;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessInstanceResult;
import com.cycrilabs.vuestra.projects.api.issues.entity.BulkIssuesResultDTO;
import com.cycrilabs.vuestra.projects.api.issues.entity.BulkUpdateIssuesDTO;

@RequestScoped
public class BulkUpdateIssuesProcess
        extends BpmnProcess<BulkUpdateIssuesDTO, BulkIssuesResultDTO> {
    public static final String BPMN_PROCESS_ID = "bulk-update-issues";

    @Override
    public String getProcessId() {
        return BPMN_PROCESS_ID;
    }

    @Override
    public BulkIssuesResultDTO createResponseData(final ProcessInstanceResult processResult) {
        final Map<String, Object> variables = processResult.getVariablesAsMap();
        return processVariableConverter.deserialize(variables.get(ProcessConstants.PROCESS_RESULT),
                BulkIssuesResultDTO.class);
    }
}
