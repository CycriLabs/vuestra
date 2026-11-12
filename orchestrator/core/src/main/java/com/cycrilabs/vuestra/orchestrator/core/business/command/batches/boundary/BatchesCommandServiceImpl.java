package com.cycrilabs.vuestra.orchestrator.core.business.command.batches.boundary;

import java.util.Map;
import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.batch.processing.api.executions.entity.BatchExecutionDTO;
import com.cycrilabs.vuestra.batch.processing.api.executions.entity.StartBatchJobDTO;
import com.cycrilabs.vuestra.batch.processing.api.schedules.boundary.BatchSchedulesService;
import com.cycrilabs.vuestra.batch.processing.api.schedules.entity.BatchScheduleDTO;
import com.cycrilabs.vuestra.batch.processing.api.schedules.entity.CreateBatchScheduleDTO;
import com.cycrilabs.vuestra.batch.processing.api.schedules.entity.UpdateBatchScheduleDTO;
import com.cycrilabs.vuestra.bpm.api.processes.boundary.ProcessStarter;
import com.cycrilabs.vuestra.bpm.api.processes.entity.EmptyDataDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.batches.boundary.BatchesCommandService;
import com.cycrilabs.vuestra.orchestrator.core.business.command.batches.control.CreateBatchScheduleProcess;
import com.cycrilabs.vuestra.orchestrator.core.business.command.batches.control.DeleteBatchScheduleProcess;
import com.cycrilabs.vuestra.orchestrator.core.business.command.batches.control.ExecuteBatchScheduleProcess;
import com.cycrilabs.vuestra.orchestrator.core.business.command.batches.control.RestartBatchExecutionProcess;
import com.cycrilabs.vuestra.orchestrator.core.business.command.batches.control.SetBatchScheduleEnabledProcess;
import com.cycrilabs.vuestra.orchestrator.core.business.command.batches.control.StartBatchJobProcess;
import com.cycrilabs.vuestra.orchestrator.core.business.command.batches.control.StopBatchExecutionProcess;
import com.cycrilabs.vuestra.orchestrator.core.business.command.batches.control.UpdateBatchScheduleProcess;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@RequestScoped
public class BatchesCommandServiceImpl implements BatchesCommandService {
    private final ProcessStarter processStarter;
    private final BatchSchedulesService schedulesService;

    @Override
    public ProcessResponseDTO<BatchExecutionDTO> start(final String jobName,
            final ProcessRequestDTO<StartBatchJobDTO> request) {
        return processStarter.startProcess(StartBatchJobProcess.class, request,
                Map.<String, Object> of(StartBatchJobProcess.JOB_NAME, jobName));
    }

    @Override
    public ProcessResponseDTO<Void> stop(final long executionId,
            final ProcessRequestDTO<EmptyDataDTO> request) {
        return processStarter.startProcess(StopBatchExecutionProcess.class, request,
                Map.<String, Object> of(StopBatchExecutionProcess.EXECUTION_ID,
                        Long.valueOf(executionId)));
    }

    @Override
    public ProcessResponseDTO<BatchExecutionDTO> restart(final long executionId,
            final ProcessRequestDTO<EmptyDataDTO> request) {
        return processStarter.startProcess(RestartBatchExecutionProcess.class, request,
                Map.<String, Object> of(StopBatchExecutionProcess.EXECUTION_ID,
                        Long.valueOf(executionId)));
    }

    @Override
    public ProcessResponseDTO<BatchScheduleDTO> createSchedule(
            final ProcessRequestDTO<CreateBatchScheduleDTO> request) {
        return processStarter.startProcess(CreateBatchScheduleProcess.class, request,
                Map.of());
    }

    @Override
    public ProcessResponseDTO<BatchScheduleDTO> updateSchedule(final UUID id,
            final ProcessRequestDTO<UpdateBatchScheduleDTO> request) throws DataNotFoundException {
        schedulesService.validateExists(id);
        return processStarter.startProcess(UpdateBatchScheduleProcess.class, request,
                scheduleVariables(id));
    }

    @Override
    public ProcessResponseDTO<Void> deleteSchedule(final UUID id) throws DataNotFoundException {
        schedulesService.validateExists(id);
        return processStarter.startProcess(DeleteBatchScheduleProcess.class,
                scheduleVariables(id));
    }

    @Override
    public ProcessResponseDTO<BatchScheduleDTO> setScheduleEnabled(final UUID id,
            final boolean enabled, final ProcessRequestDTO<EmptyDataDTO> request)
            throws DataNotFoundException {
        schedulesService.validateExists(id);
        return processStarter.startProcess(SetBatchScheduleEnabledProcess.class, request,
                Map.<String, Object> of(UpdateBatchScheduleProcess.SCHEDULE_ID, id.toString(),
                        SetBatchScheduleEnabledProcess.ENABLED, Boolean.valueOf(enabled)));
    }

    @Override
    public ProcessResponseDTO<BatchExecutionDTO> executeSchedule(final UUID id,
            final ProcessRequestDTO<EmptyDataDTO> request) throws DataNotFoundException {
        schedulesService.validateExists(id);
        return processStarter.startProcess(ExecuteBatchScheduleProcess.class, request,
                scheduleVariables(id));
    }

    private static Map<String, Object> scheduleVariables(final UUID id) {
        return Map.of(UpdateBatchScheduleProcess.SCHEDULE_ID, id.toString());
    }
}
