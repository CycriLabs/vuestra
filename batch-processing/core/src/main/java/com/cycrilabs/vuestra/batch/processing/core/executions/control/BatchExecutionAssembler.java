package com.cycrilabs.vuestra.batch.processing.core.executions.control;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.ObjectInputFilter;
import java.io.ObjectInputStream;
import java.time.Duration;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Properties;

import jakarta.enterprise.context.ApplicationScoped;

import lombok.RequiredArgsConstructor;

import io.quarkus.logging.Log;

import com.cycrilabs.vuestra.batch.processing.api.executions.entity.BatchExecutionDTO;
import com.cycrilabs.vuestra.batch.processing.api.executions.entity.BatchExecutionDetailsDTO;
import com.cycrilabs.vuestra.batch.processing.api.executions.entity.BatchExecutionStatisticsDTO;
import com.cycrilabs.vuestra.batch.processing.api.executions.entity.BatchExecutionStatus;
import com.cycrilabs.vuestra.batch.processing.api.executions.entity.BatchFailedItemDTO;
import com.cycrilabs.vuestra.batch.processing.api.executions.entity.BatchStepExecutionDTO;
import com.cycrilabs.vuestra.batch.processing.core.executions.boundary.BatchExecutionsRepository.ExecutionRow;
import com.cycrilabs.vuestra.batch.processing.core.executions.boundary.BatchExecutionsRepository;
import com.cycrilabs.vuestra.batch.processing.core.executions.entity.BatchExecution;
import com.cycrilabs.vuestra.batch.processing.core.executions.entity.BatchJobStatistics;
import com.cycrilabs.vuestra.batch.processing.core.executions.entity.JobExecutionRecord;
import com.cycrilabs.vuestra.batch.processing.core.executions.entity.StepExecutionRecord;
import com.cycrilabs.vuestra.batch.processing.core.jobs.control.BatchJobRegistry;
import com.cycrilabs.vuestra.batch.processing.core.jobs.entity.BatchJobDefinition;

/**
 * Creates the DTOs of executions from JBeret's job repository and their recorded origin.
 */
@RequiredArgsConstructor
@ApplicationScoped
public class BatchExecutionAssembler {
    /**
     * Only the statistics of the batch management are read from the persistent user data.
     */
    private static final ObjectInputFilter STATISTICS_FILTER = ObjectInputFilter.Config
            .createFilter(BatchJobStatistics.class.getPackageName()
                    + ".*;java.util.*;java.lang.*;!*");

    private final BatchJobRegistry registry;

    public BatchExecutionDTO toDTO(final ExecutionRow row) {
        return fill(new BatchExecutionDTO(), row);
    }

    /**
     * Creates the details of an execution.
     *
     * @param row the execution and its origin
     * @param parameters the job parameters of the execution
     * @param steps its steps, in order
     * @param newestOfInstance whether it is the newest execution of its job instance
     */
    public BatchExecutionDetailsDTO toDetailsDTO(final ExecutionRow row,
            final Properties parameters, final List<StepExecutionRecord> steps,
            final boolean newestOfInstance) {
        final BatchExecutionDetailsDTO dto = fill(new BatchExecutionDetailsDTO(), row);
        final Map<String, String> values = new LinkedHashMap<>();
        if (parameters != null) {
            parameters.stringPropertyNames()
                    .stream()
                    .filter(name -> !DefaultBatchJobParameters.isReserved(name))
                    .sorted()
                    .forEach(name -> values.put(name, parameters.getProperty(name)));
        }
        dto.setParameters(values);
        dto.setSteps(steps.stream().map(BatchExecutionAssembler::toStepDTO).toList());
        dto.setFailure(steps.stream()
                .map(StepExecutionRecord::getExecutionException)
                .filter(Objects::nonNull)
                .findFirst()
                .orElse(null));
        dto.setStatistics(steps.stream()
                .map(BatchExecutionAssembler::readStatistics)
                .filter(Objects::nonNull)
                .findFirst()
                .map(BatchExecutionAssembler::toStatisticsDTO)
                .orElse(null));
        dto.setStoppable(dto.getStatus().isRunning());
        dto.setRestartable(newestOfInstance && (dto.getStatus() == BatchExecutionStatus.FAILED
                || dto.getStatus() == BatchExecutionStatus.STOPPED)
                && registry.findDefinition(dto.getJobName()).isPresent());
        if (row.origin() != null) {
            dto.setRestartedExecutionId(row.origin().getRestartOf());
        }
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

    private <T extends BatchExecutionDTO> T fill(final T dto, final ExecutionRow row) {
        final JobExecutionRecord execution = row.execution();
        final String jobName = execution.getJobInstance().getJobName();
        dto.setExecutionId(execution.getId().longValue());
        dto.setJobName(jobName);
        dto.setJobDisplayName(displayName(jobName));
        dto.setStatus(row.status());
        dto.setExitStatus(execution.getExitStatus());
        dto.setCreateTime(execution.getCreateTime());
        dto.setStartTime(execution.getStartTime());
        dto.setEndTime(execution.getEndTime());
        dto.setDurationMillis(durationMillis(execution.getStartTime(),
                dto.getStatus().isRunning() ? null : execution.getEndTime()));
        final BatchExecution origin = row.origin();
        if (origin != null) {
            dto.setSource(origin.getSource());
            dto.setScheduleId(origin.getScheduleId());
            dto.setStartedBy(origin.getStartedBy());
        }
        dto.setScheduleName(row.scheduleName());
        return dto;
    }

    private static BatchStepExecutionDTO toStepDTO(final StepExecutionRecord step) {
        final BatchStepExecutionDTO dto = new BatchStepExecutionDTO();
        dto.setStepExecutionId(step.getId().longValue());
        dto.setStepName(step.getStepName());
        dto.setStatus(BatchExecutionsRepository.status(step.getBatchStatus()));
        dto.setExitStatus(step.getExitStatus());
        dto.setStartTime(step.getStartTime());
        dto.setEndTime(step.getEndTime());
        dto.setDurationMillis(durationMillis(step.getStartTime(),
                dto.getStatus().isRunning() ? null : step.getEndTime()));
        dto.setReadCount(count(step.getReadCount()));
        dto.setWriteCount(count(step.getWriteCount()));
        dto.setCommitCount(count(step.getCommitCount()));
        dto.setRollbackCount(count(step.getRollbackCount()));
        dto.setReadSkipCount(count(step.getReadSkipCount()));
        dto.setProcessSkipCount(count(step.getProcessSkipCount()));
        dto.setFilterCount(count(step.getFilterCount()));
        dto.setWriteSkipCount(count(step.getWriteSkipCount()));
        dto.setFailure(step.getExecutionException());
        return dto;
    }

    private static BatchExecutionStatisticsDTO toStatisticsDTO(
            final BatchJobStatistics statistics) {
        final BatchExecutionStatisticsDTO dto = new BatchExecutionStatisticsDTO();
        dto.setFetched(statistics.getFetched());
        dto.setProcessed(statistics.getProcessed());
        dto.setFailed(statistics.getFailed());
        dto.setSkipped(statistics.getSkipped());
        dto.setFailedItems(statistics.getFailedItems()
                .stream()
                .map(item -> new BatchFailedItemDTO(item.reference(), item.message()))
                .toList());
        dto.setFailedItemsTruncated(statistics.isFailedItemsTruncated());
        return dto;
    }

    private static BatchJobStatistics readStatistics(final StepExecutionRecord step) {
        final byte[] data = step.getPersistentUserData();
        if (data == null) {
            return null;
        }
        try (ObjectInputStream in = new ObjectInputStream(new ByteArrayInputStream(data))) {
            in.setObjectInputFilter(STATISTICS_FILTER);
            return in.readObject() instanceof final BatchJobStatistics statistics
                   ? statistics
                   : null;
        } catch (final IOException | ClassNotFoundException e) {
            Log.debugf(e, "Persistent user data of step %d are no statistics", step.getId());
            return null;
        }
    }

    private static long count(final Integer value) {
        return value == null ? 0 : value.longValue();
    }
}
