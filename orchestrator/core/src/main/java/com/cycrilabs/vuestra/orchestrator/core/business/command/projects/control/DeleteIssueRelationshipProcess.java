package com.cycrilabs.vuestra.orchestrator.core.business.command.projects.control;

import java.util.Map;

import jakarta.enterprise.context.RequestScoped;

import com.cycrilabs.vuestra.bpm.api.processes.entity.BpmnProcess;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessConstants;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessInstanceResult;
import com.cycrilabs.vuestra.orchestrator.api.business.command.projects.entity.DeleteIssueRelationshipDTO;

@RequestScoped
public class DeleteIssueRelationshipProcess
        extends BpmnProcess<DeleteIssueRelationshipDTO, String> {
    public static final String BPMN_PROCESS_ID = "delete-issue-relationship";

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
