package com.cycrilabs.vuestra.orchestrator.core.business.command.organizations.control;

import jakarta.enterprise.context.RequestScoped;

import com.cycrilabs.vuestra.bpm.api.processes.entity.BpmnProcess;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessInstanceResult;

@RequestScoped
public class RemoveTeamMemberProcess extends BpmnProcess<Void, Void> {
    public static final String BPMN_PROCESS_ID = "remove-organization-team-member";

    @Override
    public String getProcessId() {
        return BPMN_PROCESS_ID;
    }

    @Override
    public Void createResponseData(final ProcessInstanceResult processResult) {
        // No response data is expected
        return null;
    }
}
