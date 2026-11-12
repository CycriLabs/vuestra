package com.cycrilabs.vuestra.orchestrator.core.business.command.batches.control;

import java.util.Map;

import jakarta.enterprise.context.RequestScoped;

import com.cycrilabs.vuestra.batch.processing.api.schedules.entity.BatchScheduleDTO;
import com.cycrilabs.vuestra.batch.processing.api.schedules.entity.UpdateBatchScheduleDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.BpmnProcess;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessConstants;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessInstanceResult;

@RequestScoped
public class UpdateBatchScheduleProcess
        extends BpmnProcess<UpdateBatchScheduleDTO, BatchScheduleDTO> {
    public static final String BPMN_PROCESS_ID = "update-batch-schedule";
    /**
     * Process variable with the id of the schedule, used by all commands of a schedule.
     */
    public static final String SCHEDULE_ID = "scheduleId";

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
