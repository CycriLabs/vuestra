package com.cycrilabs.vuestra.orchestrator.core.business.command.batches.control;

import java.util.Map;

import jakarta.enterprise.context.RequestScoped;

import com.cycrilabs.vuestra.batch.processing.api.schedules.entity.BatchScheduleDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.BpmnProcess;
import com.cycrilabs.vuestra.bpm.api.processes.entity.EmptyDataDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessConstants;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessInstanceResult;

@RequestScoped
public class SetBatchScheduleEnabledProcess extends BpmnProcess<EmptyDataDTO, BatchScheduleDTO> {
    public static final String BPMN_PROCESS_ID = "set-batch-schedule-enabled";
    /**
     * Process variable with whether the schedule is enabled or disabled.
     */
    public static final String ENABLED = "enabled";

    @Override
    public String getProcessId() {
        return BPMN_PROCESS_ID;
    }

    @Override
    public BatchScheduleDTO createResponseData(final ProcessInstanceResult processResult) {
        final Map<String, Object> variables = processResult.getVariablesAsMap();
        return processVariableConverter.deserialize(variables.get(ProcessConstants.PROCESS_RESULT),
                BatchScheduleDTO.class);
    }
}
