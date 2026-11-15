package com.cycrilabs.vuestra.batch.processing.core.jobs.control;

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
     * Whether a stop of the execution was requested. Long-running jobs should check it between
     * units of work and return early.
     */
    boolean isStopRequested();
}
