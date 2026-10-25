package com.cycrilabs.vuestra.accounting.core.dividends.control;

import java.time.LocalDateTime;
import java.util.UUID;

import com.cycrilabs.vuestra.accounting.api.dividends.entity.DividendSyncDTO;
import com.cycrilabs.vuestra.accounting.api.dividends.entity.DividendSyncFailureDTO;
import com.cycrilabs.vuestra.accounting.api.dividends.entity.DividendSyncStatus;
import com.cycrilabs.vuestra.accounting.api.dividends.entity.DividendSyncTrigger;

/**
 * Counts the outcome of a dividend synchronization run. The run is updated by the synchronizing
 * thread and can be read by others at any time.
 */
public final class DividendSyncRun {
    /**
     * Maximum number of failures kept; further failures are only counted.
     */
    static final int MAX_FAILURES = 20;

    private final DividendSyncDTO result = new DividendSyncDTO();
    /**
     * Whether the run was stopped before all securities were processed.
     */
    private boolean aborted;

    /**
     * @param lastSuccessAt the latest successful synchronization of any security before the run;
     *         {@code null} if there was none
     */
    public DividendSyncRun(final DividendSyncTrigger trigger, final String provider,
            final boolean force, final LocalDateTime startedAt, final LocalDateTime lastSuccessAt) {
        result.setStatus(DividendSyncStatus.RUNNING);
        result.setTrigger(trigger);
        result.setProvider(provider);
        result.setForce(force);
        result.setStartedAt(startedAt);
        result.setLastSuccessAt(lastSuccessAt);
    }

    public synchronized void securities(final int count) {
        result.setSecurities(count);
    }

    /**
     * Counts a security whose dividends were read and stored.
     */
    public synchronized void succeed(final DividendSyncStore.Saved saved,
            final LocalDateTime at) {
        result.setSucceeded(result.getSucceeded() + 1);
        result.setCreated(result.getCreated() + saved.created());
        result.setUpdated(result.getUpdated() + saved.updated());
        result.setLastSuccessAt(at);
    }

    /**
     * Counts a security skipped because its dividends were synchronized recently.
     */
    public synchronized void skip() {
        result.setSkipped(result.getSkipped() + 1);
    }

    /**
     * Counts a security whose dividends could not be read or stored.
     *
     * @param ticker the ticker of the security; {@code null} if it does not exist
     */
    public synchronized void fail(final UUID securityId, final String ticker,
            final String message) {
        result.setFailed(result.getFailed() + 1);
        if (result.getFailures().size() < MAX_FAILURES) {
            result.getFailures().add(new DividendSyncFailureDTO(securityId, ticker, message));
        }
    }

    /**
     * Stops the run, e.g. because the request quota of the provider is exhausted; the securities
     * processed so far are kept.
     */
    public synchronized void abort(final String message) {
        aborted = true;
        result.setError(message);
    }

    /**
     * Finishes the run: it succeeded if no security failed and the run was not stopped, failed
     * if no security succeeded although some failed or the run was stopped, and partially failed
     * otherwise.
     *
     * @return a copy of the result
     */
    public synchronized DividendSyncDTO finish(final LocalDateTime finishedAt) {
        result.setFinishedAt(finishedAt);
        if (result.getStatus() == DividendSyncStatus.RUNNING) {
            if (!aborted && result.getFailed() == 0) {
                result.setStatus(DividendSyncStatus.SUCCEEDED);
            } else if (result.getSucceeded() == 0) {
                result.setStatus(DividendSyncStatus.FAILED);
            } else {
                result.setStatus(DividendSyncStatus.PARTIALLY_FAILED);
            }
        }
        return snapshot();
    }

    /**
     * @return a copy of the current state of the run
     */
    public synchronized DividendSyncDTO snapshot() {
        final DividendSyncDTO copy = new DividendSyncDTO();
        copy.setStatus(result.getStatus());
        copy.setTrigger(result.getTrigger());
        copy.setProvider(result.getProvider());
        copy.setForce(result.isForce());
        copy.setStartedAt(result.getStartedAt());
        copy.setFinishedAt(result.getFinishedAt());
        copy.setSecurities(result.getSecurities());
        copy.setSucceeded(result.getSucceeded());
        copy.setSkipped(result.getSkipped());
        copy.setFailed(result.getFailed());
        copy.setCreated(result.getCreated());
        copy.setUpdated(result.getUpdated());
        copy.setLastSuccessAt(result.getLastSuccessAt());
        copy.setError(result.getError());
        result.getFailures().forEach(failure -> copy.getFailures().add(
                new DividendSyncFailureDTO(failure.getSecurityId(), failure.getTicker(),
                        failure.getMessage())));
        return copy;
    }
}
