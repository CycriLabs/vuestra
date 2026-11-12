package com.cycrilabs.vuestra.orchestrator.core.business.command.batches.control;

import java.util.Map;

import jakarta.enterprise.context.RequestScoped;

import com.cycrilabs.vuestra.batch.processing.api.executions.entity.BatchExecutionDTO;
import com.cycrilabs.vuestra.batch.processing.api.executions.entity.StartBatchJobDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.BpmnProcess;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessConstants;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessInstanceResult;

@RequestScoped
public class StartBatchJobProcess extends BpmnProcess<StartBatchJobDTO, BatchExecutionDTO> {
    public static final String BPMN_PROCESS_ID = "start-batch-job";
    /**
     * Process variable with the name of the job to start.
     */
    public static final String JOB_NAME = "jobName";

    @Override
    public String getProcessId() {
        return BPMN_PROCESS_ID;
    }

    @Override
    public BatchExecutionDTO createResponseData(final ProcessInstanceResult processResult) {
        final Map<String, Object> variables = processResult.getVariablesAsMap();
        return processVariableConverter.deserialize(variables.get(ProcessConstants.PROCESS_RESULT),
                BatchExecutionDTO.class);
    }
}
