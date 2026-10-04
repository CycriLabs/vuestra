package com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.control;

import jakarta.enterprise.context.RequestScoped;

import com.cycrilabs.vuestra.bpm.api.processes.entity.BpmnProcess;
import com.cycrilabs.vuestra.bpm.api.processes.entity.EmptyDataDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessInstanceResult;

@RequestScoped
public class DeleteExchangeRateProcess extends BpmnProcess<EmptyDataDTO, Void> {
    public static final String BPMN_PROCESS_ID = "delete-exchange-rate";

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
