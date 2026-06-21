package com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.control;

import jakarta.enterprise.context.RequestScoped;

import com.cycrilabs.vuestra.accounting.api.institutions.entity.UpdateInstitutionDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.BpmnProcess;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessInstanceResult;

@RequestScoped
public class UpdateInstitutionProcess extends BpmnProcess<UpdateInstitutionDTO, Void> {
    public static final String BPMN_PROCESS_ID = "update-accounts-institution";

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
