package com.cycrilabs.vuestra.batch.processing.core.schedules.control;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.context.control.ActivateRequestContext;

import lombok.RequiredArgsConstructor;

import io.quarkus.logging.Log;

import com.cycrilabs.vuestra.batch.processing.api.common.InvalidBatchRequestException;
import com.cycrilabs.vuestra.batch.processing.api.executions.entity.BatchExecutionSource;
import com.cycrilabs.vuestra.batch.processing.api.executions.entity.BatchJobAlreadyRunningException;
import com.cycrilabs.vuestra.batch.processing.core.jobs.entity.BatchJobDefinition;
import com.cycrilabs.vuestra.batch.processing.core.executions.control.BatchJobLauncher;
import com.cycrilabs.vuestra.batch.processing.core.jobs.control.BatchJobRegistry;
import com.cycrilabs.vuestra.batch.processing.core.schedules.boundary.BatchSchedulesRepository;
import com.cycrilabs.vuestra.batch.processing.core.schedules.entity.BatchSchedule;

/**
 * Starts the batch job of a schedule when its trigger fires. The schedule is read again, since
 * it is the source of truth: deleted or disabled schedules do not start anything.
 */
@RequiredArgsConstructor
@ApplicationScoped
public class BatchScheduleRunner {
    private final BatchSchedulesRepository repository;
    private final BatchJobRegistry registry;
    private final BatchJobLauncher launcher;

    @ActivateRequestContext
    public void fire(final UUID scheduleId) {
        final Optional<BatchSchedule> found = repository.find(scheduleId);
        if (found.isEmpty() || !found.get().isEnabled()) {
            Log.infof("Skipped schedule %s: it was deleted or disabled", scheduleId);
            return;
        }
        final BatchSchedule schedule = found.get();
        final Optional<BatchJobDefinition> definition = registry.findDefinition(
                schedule.getJobName());
        if (definition.isEmpty()) {
            Log.warnf("Skipped schedule \"%s\": job \"%s\" is not in the catalog",
                    schedule.getName(), schedule.getJobName());
            return;
        }
        try {
            final Map<String, String> parameters = BatchSchedules.resolveParameters(
                    definition.get(), schedule.getParameters());
            final long executionId = launcher.start(schedule.getJobName(), parameters,
                    new BatchJobLauncher.Origin(BatchExecutionSource.SCHEDULED, scheduleId, null,
                            null));
            Log.infof("Schedule \"%s\" started execution %d of job \"%s\"", schedule.getName(),
                    Long.valueOf(executionId), schedule.getJobName());
        } catch (final BatchJobAlreadyRunningException e) {
            Log.infof("Skipped schedule \"%s\": %s", schedule.getName(), e.getMessage());
        } catch (final InvalidBatchRequestException e) {
            Log.errorf("Schedule \"%s\" cannot start job \"%s\": %s", schedule.getName(),
                    schedule.getJobName(), e.getMessage());
        }
    }
}
