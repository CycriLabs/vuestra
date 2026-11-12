package com.cycrilabs.vuestra.orchestrator.core.business.command.batches.control;

import jakarta.enterprise.context.RequestScoped;

import com.cycrilabs.vuestra.bpm.api.processes.entity.BpmnProcess;
import com.cycrilabs.vuestra.bpm.api.processes.entity.EmptyDataDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessInstanceResult;

@RequestScoped
public class StopBatchExecutionProcess extends BpmnProcess<EmptyDataDTO, Void> {
    public static final String BPMN_PROCESS_ID = "stop-batch-execution";
    /**
     * Process variable with the id of the execution, also used by the restart.
     */
    public static final String EXECUTION_ID = "executionId";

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
