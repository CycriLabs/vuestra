package com.cycrilabs.vuestra.accounting.core.sync.control;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Supplier;

import jakarta.enterprise.context.ApplicationScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.batch.processing.api.executions.boundary.BatchExecutionsService;
import com.cycrilabs.vuestra.batch.processing.api.executions.entity.BatchJobAlreadyRunningException;
import com.cycrilabs.vuestra.batch.processing.api.executions.entity.StartBatchJobDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

/**
 * Starts the batch jobs of the synchronizations for the manual starts of the finances, so that
 * these runs show up in the execution history like the scheduled ones.
 */
@RequiredArgsConstructor
@ApplicationScoped
public class SyncBatchJobs {
    private final BatchExecutionsService executions;

    /**
     * Checks that the batch job may start now.
     *
     * @param inProgress the exception to throw if the job is running
     */
    public void validateStart(final String jobName, final Map<String, String> parameters,
            final Supplier<? extends RuntimeException> inProgress) {
        try {
            executions.validateStart(jobName, request(parameters));
        } catch (final BatchJobAlreadyRunningException e) {
            throw inProgress.get();
        } catch (final DataNotFoundException e) {
            throw new IllegalStateException(e.getMessage(), e);
        }
    }

    /**
     * Starts the batch job that executes a reserved run as the current user; releases the run if
     * the job does not start.
     *
     * @param release ends the reserved run with the given reason
     * @param inProgress the exception to throw if the job is running
     */
    public void start(final String jobName, final Map<String, String> parameters,
            final Consumer<String> release,
            final Supplier<? extends RuntimeException> inProgress) {
        try {
            executions.start(jobName, request(parameters));
        } catch (final BatchJobAlreadyRunningException e) {
            release.accept(e.getMessage());
            throw inProgress.get();
        } catch (final DataNotFoundException | RuntimeException e) {
            release.accept("The batch job could not be started: " + e.getMessage());
            throw e instanceof final RuntimeException runtime
                  ? runtime
                  : new IllegalStateException(e.getMessage(), e);
        }
    }

    private static StartBatchJobDTO request(final Map<String, String> parameters) {
        final StartBatchJobDTO request = new StartBatchJobDTO();
        request.setParameters(new HashMap<>(parameters));
        return request;
    }
}
