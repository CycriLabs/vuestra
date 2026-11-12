package com.cycrilabs.vuestra.batch.processing.api.jobs.boundary;

import com.cycrilabs.vuestra.batch.processing.api.executions.entity.BatchExecutionSource;

/**
 * The running execution of a {@link BatchJob}: its validated parameters and the business-level
 * statistics shown in the execution details.
 */
public interface BatchJobContext {
    /**
     * Id of the execution in the batch runtime.
     */
    long executionId();

    BatchJobParameters parameters();

    /**
     * Whether the execution was started by a user or by a schedule; restarts are manual.
     */
    BatchExecutionSource source();

    /**
     * Adds to the number of business objects the job fetched for processing.
     */
    void addFetched(long count);

    /**
     * Adds to the number of business objects processed successfully.
     */
    void addProcessed(long count);

    /**
     * Adds to the number of business objects skipped, e.g. because nothing had to be done.
     */
    void addSkipped(long count);

    /**
     * Counts a business object that failed. The first failures are kept with their reference and
     * message; neither may contain payloads or sensitive data.
     *
     * @param reference identifies the business object, e.g. {@code security AAPL}
     * @param message why it failed
     */
    void addFailed(String reference, String message);

    /**
     * Counts business objects that failed without keeping them, e.g. the failures beyond those a
     * job keeps itself.
     */
    void addFailed(long count);

    /**
     * Whether a stop of the execution was requested. Long-running jobs should check it between
     * units of work and return early.
     */
    boolean isStopRequested();
}
