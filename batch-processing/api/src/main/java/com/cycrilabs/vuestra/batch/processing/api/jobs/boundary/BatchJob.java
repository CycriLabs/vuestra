package com.cycrilabs.vuestra.batch.processing.api.jobs.boundary;

import com.cycrilabs.vuestra.batch.processing.api.jobs.entity.BatchJobDefinition;

/**
 * A job of the batch catalog. Modules declare their jobs as CDI beans implementing this
 * interface, next to the implementation of the job; batch-processing runs them with JBeret, so the
 * implementation needs no knowledge of the batch runtime.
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
