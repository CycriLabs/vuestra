package com.cycrilabs.vuestra.batch.processing.core.executions.control;

import java.text.MessageFormat;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.UUID;

import jakarta.batch.operations.JobExecutionAlreadyCompleteException;
import jakarta.batch.operations.JobExecutionNotMostRecentException;
import jakarta.batch.operations.JobOperator;
import jakarta.batch.operations.JobRestartException;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;

import org.jberet.job.model.Job;
import org.jberet.operations.AbstractJobOperator;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.batch.processing.api.common.InvalidBatchRequestException;
import com.cycrilabs.vuestra.batch.processing.api.executions.entity.BatchExecutionSource;
import com.cycrilabs.vuestra.batch.processing.api.executions.entity.BatchJobAlreadyRunningException;
import com.cycrilabs.vuestra.batch.processing.core.jobs.entity.BatchJobDefinition;
import com.cycrilabs.vuestra.batch.processing.core.executions.boundary.BatchExecutionsRepository;
import com.cycrilabs.vuestra.batch.processing.core.executions.entity.BatchExecution;
import com.cycrilabs.vuestra.batch.processing.core.jobs.control.BatchJobRegistry;

/**
 * Starts catalog jobs with JBeret; the single path of manual and scheduled starts. Enforces the
 * concurrency policy of the job and records the origin of each execution.
 */
@RequiredArgsConstructor
@ApplicationScoped
public class BatchJobLauncher {
    /**
     * JBeret job property with the {@link BatchExecutionSource} of an execution. Parameter names
     * start with a letter, so it cannot clash with a parameter.
     */
    public static final String SOURCE_PROPERTY = "_source";

    private final BatchJobRegistry registry;
    private final BatchExecutionsRepository repository;
    private final JobOperator jobOperator;

    /**
     * Starts a job in the background. The start of a job that does not allow concurrent
     * executions is serialized by a database lock, so two starts cannot both pass the check, also
     * on different instances. JBeret records the execution outside of this transaction.
     *
     * @param jobName the job of the catalog
     * @param parameters the resolved and validated parameters
     * @param origin what starts the execution
     * @return the id of the JBeret execution
     * @throws BatchJobAlreadyRunningException if the job runs and must not run concurrently
     */
    @Transactional(Transactional.TxType.REQUIRES_NEW)
    public long start(final String jobName, final Map<String, String> parameters,
            final Origin origin) {
        final BatchJobDefinition definition = registry.findDefinition(jobName)
                .orElseThrow(() -> new IllegalArgumentException(
                        MessageFormat.format("No batch job \"{0}\" found.", jobName)));
        final Job job = registry.findJBeretJob(jobName).orElseThrow();
        if (!definition.isConcurrentExecutionAllowed()) {
            repository.lockJob(jobName);
            checkNotRunning(definition);
        }

        final Properties properties = new Properties();
        properties.putAll(parameters);
        properties.setProperty(SOURCE_PROPERTY, origin.source().name());
        final long executionId = ((AbstractJobOperator) jobOperator).start(job, properties);

        final BatchExecution execution = new BatchExecution();
        execution.setExecutionId(executionId);
        execution.setSource(origin.source());
        execution.setScheduleId(origin.scheduleId());
        execution.setStartedBy(origin.startedBy());
        execution.setRestartOf(origin.restartOf());
        repository.persist(execution);
        return executionId;
    }

    /**
     * Restarts a failed or stopped execution with its parameters; enforces the concurrency policy
     * like a start.
     *
     * @param executionId the execution to restart
     * @param startedBy the user name of the user restarting it
     * @return the id of the new JBeret execution
     * @throws BatchJobAlreadyRunningException if the job runs and must not run concurrently
     * @throws InvalidBatchRequestException if JBeret refuses the restart
     */
    @Transactional(Transactional.TxType.REQUIRES_NEW)
    public long restart(final long executionId, final String jobName, final String startedBy) {
        final BatchJobDefinition definition = registry.findDefinition(jobName)
                .orElseThrow(() -> new InvalidBatchRequestException(MessageFormat.format(
                        "Job \"{0}\" is no longer in the catalog.", jobName)));
        if (!definition.isConcurrentExecutionAllowed()) {
            repository.lockJob(jobName);
            checkNotRunning(definition);
        }

        final long newExecutionId;
        try {
            final Properties properties = new Properties();
            properties.setProperty(SOURCE_PROPERTY, BatchExecutionSource.MANUAL.name());
            newExecutionId = jobOperator.restart(executionId, properties);
        } catch (final JobExecutionAlreadyCompleteException | JobExecutionNotMostRecentException
                       | JobRestartException e) {
            throw new InvalidBatchRequestException(MessageFormat.format(
                    "Execution {0} cannot be restarted: {1}", String.valueOf(executionId),
                    e.getMessage()));
        }

        final BatchExecution execution = new BatchExecution();
        execution.setExecutionId(newExecutionId);
        execution.setSource(BatchExecutionSource.MANUAL);
        repository.find(executionId).ifPresent(original ->
                execution.setScheduleId(original.getScheduleId()));
        execution.setStartedBy(startedBy);
        execution.setRestartOf(executionId);
        repository.persist(execution);
        return newExecutionId;
    }

    /**
     * Rejects a start while an execution of a job that does not allow concurrent executions is
     * running.
     *
     * @throws BatchJobAlreadyRunningException if the job is running
     */
    public void checkNotRunning(final BatchJobDefinition definition) {
        if (definition.isConcurrentExecutionAllowed()) {
            return;
        }
        final List<Long> running = repository.findRunningExecutionIds(definition.getJobName());
        if (!running.isEmpty()) {
            throw new BatchJobAlreadyRunningException(definition.getJobName(),
                    running.getFirst().longValue());
        }
    }

    /**
     * What starts an execution.
     *
     * @param source manual or scheduled
     * @param scheduleId the schedule that starts it, if any
     * @param startedBy the user name of a manual start
     * @param restartOf the execution that is restarted, if any
     */
    public record Origin(BatchExecutionSource source, UUID scheduleId, String startedBy,
                         Long restartOf) {
        public static Origin manual(final String startedBy) {
            return new Origin(BatchExecutionSource.MANUAL, null, startedBy, null);
        }
    }
}
