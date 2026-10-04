package com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.control;

import jakarta.enterprise.context.RequestScoped;

import com.cycrilabs.vuestra.accounting.api.transfers.entity.ConfirmTransferDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.BpmnProcess;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessInstanceResult;

@RequestScoped
public class ConfirmTransferProcess extends BpmnProcess<ConfirmTransferDTO, Void> {
    public static final String BPMN_PROCESS_ID = "confirm-transfer";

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
