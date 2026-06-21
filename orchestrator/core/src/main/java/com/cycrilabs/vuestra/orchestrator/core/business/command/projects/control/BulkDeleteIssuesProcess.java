package com.cycrilabs.vuestra.orchestrator.core.business.command.projects.control;

import java.util.Map;

import jakarta.enterprise.context.RequestScoped;

import com.cycrilabs.vuestra.bpm.api.processes.entity.BpmnProcess;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessConstants;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessInstanceResult;
import com.cycrilabs.vuestra.projects.api.issues.entity.BulkDeleteIssuesDTO;

@RequestScoped
public class BulkDeleteIssuesProcess extends BpmnProcess<BulkDeleteIssuesDTO, String> {
    public static final String BPMN_PROCESS_ID = "bulk-delete-issues";

    @Override
    public String getProcessId() {
        return BPMN_PROCESS_ID;
    }

    @Override
    public String createResponseData(final ProcessInstanceResult processResult) {
        final Map<String, Object> variables = processResult.getVariablesAsMap();
        return String.valueOf(variables.get(ProcessConstants.PROCESS_RESULT));
    }
}
