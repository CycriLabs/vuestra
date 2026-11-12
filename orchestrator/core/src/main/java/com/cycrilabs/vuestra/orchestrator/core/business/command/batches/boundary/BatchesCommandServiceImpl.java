package com.cycrilabs.vuestra.orchestrator.core.business.command.batches.boundary;

import java.util.Map;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.batch.processing.api.executions.entity.BatchExecutionDTO;
import com.cycrilabs.vuestra.batch.processing.api.executions.entity.StartBatchJobDTO;
import com.cycrilabs.vuestra.bpm.api.processes.boundary.ProcessStarter;
import com.cycrilabs.vuestra.bpm.api.processes.entity.EmptyDataDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.batches.boundary.BatchesCommandService;
import com.cycrilabs.vuestra.orchestrator.core.business.command.batches.control.RestartBatchExecutionProcess;
import com.cycrilabs.vuestra.orchestrator.core.business.command.batches.control.StartBatchJobProcess;
import com.cycrilabs.vuestra.orchestrator.core.business.command.batches.control.StopBatchExecutionProcess;

@RequiredArgsConstructor
@RequestScoped
public class BatchesCommandServiceImpl implements BatchesCommandService {
    private final ProcessStarter processStarter;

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
}
