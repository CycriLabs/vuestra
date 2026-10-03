package com.cycrilabs.vuestra.orchestrator.core.business.command.projects.control;

import jakarta.enterprise.context.RequestScoped;

import com.cycrilabs.vuestra.bpm.api.processes.entity.BpmnProcess;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessInstanceResult;
import com.cycrilabs.vuestra.projects.api.issues.entity.UpdateIssueDTO;

@RequestScoped
public class UpdateIssueProcess extends BpmnProcess<UpdateIssueDTO, String> {
    public static final String BPMN_PROCESS_ID = "update-project-issue";

    @Override
    public String getProcessId() {
        return BPMN_PROCESS_ID;
    }

    @Override
    public String createResponseData(final ProcessInstanceResult processResult) {
        return null;
    }
}
