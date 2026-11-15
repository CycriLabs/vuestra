package com.cycrilabs.vuestra.batch.processing.core.executions.boundary;

import java.text.MessageFormat;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import jakarta.batch.operations.JobExecutionNotRunningException;
import jakarta.batch.operations.JobOperator;
import jakarta.enterprise.context.ApplicationScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.batch.processing.api.common.InvalidBatchRequestException;
import com.cycrilabs.vuestra.batch.processing.api.executions.boundary.BatchExecutionsService;
import com.cycrilabs.vuestra.batch.processing.api.executions.entity.BatchExecutionDTO;
import com.cycrilabs.vuestra.batch.processing.api.executions.entity.BatchExecutionDetailsDTO;
import com.cycrilabs.vuestra.batch.processing.api.executions.entity.BatchExecutionsFilterDTO;
import com.cycrilabs.vuestra.batch.processing.api.executions.entity.StartBatchJobDTO;
import com.cycrilabs.vuestra.batch.processing.api.jobs.entity.BatchJobParameterDTO;
import com.cycrilabs.vuestra.batch.processing.core.executions.boundary.BatchExecutionsRepository.ExecutionRow;
import com.cycrilabs.vuestra.batch.processing.core.executions.control.BatchExecutionAssembler;
import com.cycrilabs.vuestra.batch.processing.core.executions.control.BatchJobLauncher;
import com.cycrilabs.vuestra.batch.processing.core.jobs.control.BatchJobParameterValues;
import com.cycrilabs.vuestra.batch.processing.core.jobs.control.BatchJobRegistry;
import com.cycrilabs.vuestra.batch.processing.core.jobs.entity.BatchJobDefinition;
import com.cycrilabs.vuestra.security.ext.user.AuthenticatedUser;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@ApplicationScoped
public class BatchExecutionsServiceImpl implements BatchExecutionsService {
    private static final String MANUAL_EXECUTIONS = "manual executions";

    private final BatchJobRegistry registry;
    private final BatchJobLauncher launcher;
    private final BatchExecutionAssembler assembler;
    private final AuthenticatedUser authenticatedUser;
    private final BatchExecutionsRepository repository;
    private final JobOperator jobOperator;

    @Override
    public void validateStart(final String jobName, final StartBatchJobDTO request)
            throws DataNotFoundException {
        final BatchJobDefinition definition = findDefinition(jobName);
        resolveParameters(definition, request);
        launcher.checkNotRunning(definition);
    }

    @Override
    public BatchExecutionDTO start(final String jobName, final StartBatchJobDTO request)
            throws DataNotFoundException {
        final BatchJobDefinition definition = findDefinition(jobName);
        final Map<String, String> parameters = BatchJobParameterValues.toJobParameters(
                resolveParameters(definition, request));
        final long executionId = launcher.start(jobName, parameters,
                BatchJobLauncher.Origin.manual(authenticatedUser.getPreferredUsername()));
        return readSummary(executionId);
    }

    @Override
    public ListDTO<BatchExecutionDTO> read(final BatchExecutionsFilterDTO filter) {
        final List<BatchExecutionDTO> executions = repository.findByFilter(filter)
                .stream()
                .map(assembler::toDTO)
                .toList();
        return new ListDTO<>(executions, Long.valueOf(repository.countByFilter(filter)));
    }

    @Override
    public List<BatchExecutionDTO> readRunning(final String jobName) {
        return repository.findRunningExecutionIds(jobName)
                .stream()
                .map(repository::findExecution)
                .flatMap(Optional::stream)
                .map(assembler::toDTO)
                .toList();
    }

    @Override
    public BatchExecutionDetailsDTO read(final long executionId) throws DataNotFoundException {
        final ExecutionRow row = findExecution(executionId);
        return assembler.toDetailsDTO(row, jobOperator.getParameters(executionId),
                repository.findSteps(executionId),
                repository.isNewestOfInstance(row.execution()));
    }

    @Override
    public void validateStop(final long executionId) throws DataNotFoundException {
        checkRunning(findExecution(executionId));
    }

    @Override
    public void stop(final long executionId) throws DataNotFoundException {
        checkRunning(findExecution(executionId));
        try {
            jobOperator.stop(executionId);
        } catch (final JobExecutionNotRunningException e) {
            throw notRunning(executionId);
        }
    }

    @Override
    public void validateRestart(final long executionId) throws DataNotFoundException {
        final BatchExecutionDetailsDTO execution = read(executionId);
        if (!execution.isRestartable()) {
            throw new InvalidBatchRequestException(MessageFormat.format(
                    "Execution {0} cannot be restarted: only the newest execution of a job that "
                            + "failed or was stopped can be.", String.valueOf(executionId)));
        }
        launcher.checkNotRunning(findDefinition(execution.getJobName()));
    }

    @Override
    public BatchExecutionDTO restart(final long executionId) throws DataNotFoundException {
        validateRestart(executionId);
        final String jobName = findExecution(executionId).execution().getJobInstance().getJobName();
        final long newExecutionId = launcher.restart(executionId, jobName,
                authenticatedUser.getPreferredUsername());
        return readSummary(newExecutionId);
    }

    private BatchExecutionDTO readSummary(final long executionId) {
        return repository.findExecution(executionId)
                .map(assembler::toDTO)
                .orElseThrow(() -> new IllegalStateException(
                        "Started execution " + executionId + " not found."));
    }

    private ExecutionRow findExecution(final long executionId) throws DataNotFoundException {
        return repository.findExecution(executionId)
                .orElseThrow(() -> new DataNotFoundException(MessageFormat.format(
                        "No batch execution {0} found.", String.valueOf(executionId))));
    }

    private static void checkRunning(final ExecutionRow row) {
        if (!row.status().isRunning()) {
            throw notRunning(row.execution().getId().longValue());
        }
    }

    private static InvalidBatchRequestException notRunning(final long executionId) {
        return new InvalidBatchRequestException(MessageFormat.format(
                "Execution {0} is not running.", String.valueOf(executionId)));
    }

    private BatchJobDefinition findDefinition(final String jobName)
            throws DataNotFoundException {
        return registry.findDefinition(jobName)
                .orElseThrow(() -> new DataNotFoundException(
                        MessageFormat.format("No batch job \"{0}\" found.", jobName)));
    }

    private static Map<String, Object> resolveParameters(final BatchJobDefinition definition,
            final StartBatchJobDTO request) {
        return BatchJobParameterValues.resolve(definition,
                request == null ? null : request.getParameters(),
                BatchJobParameterDTO::isManuallyChangeable, MANUAL_EXECUTIONS);
    }
}
