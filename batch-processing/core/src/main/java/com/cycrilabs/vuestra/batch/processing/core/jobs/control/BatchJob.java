package com.cycrilabs.vuestra.batch.processing.core.jobs.control;

import com.cycrilabs.vuestra.batch.processing.core.jobs.entity.BatchJobDefinition;

/**
 * A job of the batch catalog, declared as a CDI bean of batch-processing. The domains know nothing
 * of jobs: a job only calls the service of its domain that does the work, through the api of the
 * domain, and reports the result as statistics. batch-processing runs the jobs with JBeret, so a
 * job needs no knowledge of the batch runtime.
 * <p>
 * A job runs on a thread of the batch runtime, without a user and outside of any transaction of
 * the caller that started it. A request context is active while it runs.
 */
public interface BatchJob {
    BatchJobDefinition definition();

    /**
     * Runs the job. The execution fails if an exception is thrown; its message and stack trace
     * are shown in the execution details.
     *
     * @param context the parameters of the execution and the recorder of its statistics
     */
    void execute(BatchJobContext context) throws Exception;
}
