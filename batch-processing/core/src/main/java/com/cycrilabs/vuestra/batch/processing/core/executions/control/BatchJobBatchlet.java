package com.cycrilabs.vuestra.batch.processing.core.executions.control;

import java.text.MessageFormat;
import java.util.Properties;

import jakarta.batch.api.AbstractBatchlet;
import jakarta.batch.operations.JobOperator;
import jakarta.batch.runtime.context.JobContext;
import jakarta.batch.runtime.context.StepContext;
import jakarta.enterprise.context.Dependent;
import jakarta.inject.Inject;
import jakarta.inject.Named;

import io.quarkus.arc.Arc;
import io.quarkus.arc.InjectableContext;
import io.quarkus.arc.ManagedContext;
import io.quarkus.arc.Unremovable;
import io.quarkus.logging.Log;

import com.cycrilabs.vuestra.batch.processing.api.executions.entity.BatchExecutionSource;
import com.cycrilabs.vuestra.batch.processing.core.jobs.control.BatchJob;
import com.cycrilabs.vuestra.batch.processing.core.jobs.control.BatchJobRegistry;

/**
 * Runs the {@link BatchJob} of the catalog whose name is the name of the JBeret job. The
 * statistics recorded by the job are stored as persistent user data of the step, also if the job
 * fails. The exit status is {@value #COMPLETED_WITH_FAILURES} if the job counted failed business
 * objects.
 * <p>
 * The job runs in its own request context. The executor of JBeret propagates the request context
 * of the thread that started the job, e.g. of the REST request or of the schedule runner, which
 * ends right after the start; request-scoped beans of that context are no longer usable while the
 * job runs, and {@code @ActivateRequestContext} keeps it because it is still marked active.
 */
@Unremovable
@Named(BatchJobRegistry.BATCHLET)
@Dependent
public class BatchJobBatchlet extends AbstractBatchlet {
    public static final String COMPLETED = "COMPLETED";
    public static final String COMPLETED_WITH_FAILURES = "COMPLETED_WITH_FAILURES";
    public static final String STOPPED = "STOPPED";

    @Inject
    JobContext jobContext;
    @Inject
    StepContext stepContext;
    @Inject
    JobOperator jobOperator;
    @Inject
    BatchJobRegistry registry;

    private volatile boolean stopRequested;

    @Override
    public String process() throws Exception {
        final ManagedContext requestContext = Arc.container().requestContext();
        final InjectableContext.ContextState propagated =
                requestContext.isActive() ? requestContext.getState() : null;
        requestContext.activate();
        try {
            return run();
        } finally {
            requestContext.terminate();
            if (propagated != null) {
                requestContext.activate(propagated);
            }
        }
    }

    private String run() throws Exception {
        final String jobName = jobContext.getJobName();
        final BatchJob job = registry.findJob(jobName)
                .orElseThrow(() -> new IllegalStateException(
                        MessageFormat.format("No batch job \"{0}\" found.", jobName)));
        final long executionId = jobContext.getExecutionId();
        final Properties properties = jobOperator.getParameters(executionId);
        final DefaultBatchJobContext context = new DefaultBatchJobContext(executionId,
                new DefaultBatchJobParameters(properties), source(properties),
                () -> stopRequested);

        Log.infof("Running batch job %s (execution %d)", jobName, Long.valueOf(executionId));
        try {
            job.execute(context);
        } finally {
            if (!context.statistics().isEmpty()) {
                stepContext.setPersistentUserData(context.statistics());
            }
        }

        final String exitStatus;
        if (stopRequested) {
            exitStatus = STOPPED;
        } else if (context.statistics().getFailed() > 0) {
            exitStatus = COMPLETED_WITH_FAILURES;
        } else {
            exitStatus = COMPLETED;
        }
        jobContext.setExitStatus(exitStatus);
        return exitStatus;
    }

    /**
     * The source the launcher recorded; executions started otherwise count as manual.
     */
    private static BatchExecutionSource source(final Properties properties) {
        final String source = properties == null
                              ? null
                              : properties.getProperty(BatchJobLauncher.SOURCE_PROPERTY);
        return BatchExecutionSource.SCHEDULED.name().equals(source)
               ? BatchExecutionSource.SCHEDULED
               : BatchExecutionSource.MANUAL;
    }

    @Override
    public void stop() {
        stopRequested = true;
    }
}
