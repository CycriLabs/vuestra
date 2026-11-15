package com.cycrilabs.vuestra.batch.processing.core.executions.control;

import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.Optional;

import jakarta.batch.operations.JobOperator;
import jakarta.batch.runtime.JobExecution;
import jakarta.enterprise.context.ApplicationScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.batch.processing.api.executions.entity.BatchExecutionDTO;
import com.cycrilabs.vuestra.batch.processing.api.executions.entity.BatchExecutionStatus;
import com.cycrilabs.vuestra.batch.processing.core.jobs.entity.BatchJobDefinition;
import com.cycrilabs.vuestra.batch.processing.core.executions.boundary.BatchExecutionsRepository;
import com.cycrilabs.vuestra.batch.processing.core.executions.entity.BatchExecution;
import com.cycrilabs.vuestra.batch.processing.core.jobs.control.BatchJobRegistry;

/**
 * Creates the {@link BatchExecutionDTO} of an execution from JBeret's job execution and its
 * recorded origin.
 */
@RequiredArgsConstructor
@ApplicationScoped
public class BatchExecutionAssembler {
    private final JobOperator jobOperator;
    private final BatchExecutionsRepository repository;
    private final BatchJobRegistry registry;

    public BatchExecutionDTO toDTO(final long executionId) {
        final JobExecution execution = jobOperator.getJobExecution(executionId);
        final BatchExecutionDTO dto = new BatchExecutionDTO();
        dto.setExecutionId(executionId);
        dto.setJobName(execution.getJobName());
        dto.setJobDisplayName(displayName(execution.getJobName()));
        dto.setStatus(BatchExecutionStatus.valueOf(execution.getBatchStatus().name()));
        dto.setExitStatus(execution.getExitStatus());
        dto.setCreateTime(toInstant(execution.getCreateTime()));
        dto.setStartTime(toInstant(execution.getStartTime()));
        dto.setEndTime(toInstant(execution.getEndTime()));
        dto.setDurationMillis(durationMillis(dto.getStartTime(), dto.getEndTime()));
        final Optional<BatchExecution> origin = repository.find(executionId);
        origin.ifPresent(o -> {
            dto.setSource(o.getSource());
            dto.setScheduleId(o.getScheduleId());
            dto.setStartedBy(o.getStartedBy());
        });
        return dto;
    }

    /**
     * Display name of a job, or its name if it is no longer in the catalog.
     */
    public String displayName(final String jobName) {
        return registry.findDefinition(jobName)
                .map(BatchJobDefinition::getDisplayName)
                .orElse(jobName);
    }

    /**
     * Time from start to end, or until now while running; {@code null} before the start.
     */
    public static Long durationMillis(final Instant start, final Instant end) {
        if (start == null) {
            return null;
        }
        return Long.valueOf(Duration.between(start, end == null ? Instant.now() : end).toMillis());
    }

    private static Instant toInstant(final Date date) {
        return date == null ? null : date.toInstant();
    }
}
