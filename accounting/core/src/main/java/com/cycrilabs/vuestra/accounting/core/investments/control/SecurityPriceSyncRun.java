package com.cycrilabs.vuestra.accounting.core.investments.control;

import java.time.LocalDateTime;
import java.util.UUID;

import com.cycrilabs.vuestra.accounting.api.investments.entity.SecurityPriceSyncDTO;
import com.cycrilabs.vuestra.accounting.api.investments.entity.SecurityPriceSyncFailureDTO;
import com.cycrilabs.vuestra.accounting.api.investments.entity.SecurityPriceSyncStatus;
import com.cycrilabs.vuestra.accounting.api.investments.entity.SecurityPriceSyncTrigger;

/**
 * Counts the outcome of a price synchronization run. The run is updated by the synchronizing
 * thread and can be read by others at any time.
 */
public final class SecurityPriceSyncRun {
    /**
     * Maximum number of failures kept; further failures are only counted.
     */
    static final int MAX_FAILURES = 20;

    private final SecurityPriceSyncDTO result = new SecurityPriceSyncDTO();
    /**
     * Whether the run was stopped before all securities were processed.
     */
    private boolean aborted;

    /**
     * @param lastSuccessAt the end of the last earlier run that did not fail; {@code null} if
     *         there was none
     */
    public SecurityPriceSyncRun(final SecurityPriceSyncTrigger trigger, final String provider,
            final LocalDateTime startedAt, final LocalDateTime lastSuccessAt) {
        result.setStatus(SecurityPriceSyncStatus.RUNNING);
        result.setTrigger(trigger);
        result.setProvider(provider);
        result.setStartedAt(startedAt);
        result.setLastSuccessAt(lastSuccessAt);
    }

    public synchronized void securities(final int count) {
        result.setSecurities(count);
    }

    /**
     * Counts a security whose quote was retrieved and applied.
     */
    public synchronized void succeed() {
        result.setSucceeded(result.getSucceeded() + 1);
    }

    /**
     * Counts a security whose quote could not be retrieved or saved.
     *
     * @param ticker the ticker of the security; {@code null} if it does not exist
     */
    public synchronized void fail(final UUID securityId, final String ticker,
            final String message) {
        result.setFailed(result.getFailed() + 1);
        if (result.getFailures().size() < MAX_FAILURES) {
            result.getFailures().add(new SecurityPriceSyncFailureDTO(securityId, ticker, message));
        }
    }

    /**
     * Stops the run, e.g. because the provider limits the request rate; the securities processed
     * so far are kept.
     */
    public synchronized void abort(final String message) {
        aborted = true;
        result.setError(message);
    }

    /**
     * Finishes the run: it succeeded if every security succeeded, failed if none did although
     * some were selected and partially failed otherwise. A run that did not fail becomes the last
     * success.
     *
     * @return a copy of the result
     */
    public synchronized SecurityPriceSyncDTO finish(final LocalDateTime finishedAt) {
        result.setFinishedAt(finishedAt);
        if (result.getStatus() == SecurityPriceSyncStatus.RUNNING) {
            if (!aborted && result.getFailed() == 0) {
                result.setStatus(SecurityPriceSyncStatus.SUCCEEDED);
            } else if (result.getSucceeded() == 0) {
                result.setStatus(SecurityPriceSyncStatus.FAILED);
            } else {
                result.setStatus(SecurityPriceSyncStatus.PARTIALLY_FAILED);
            }
            if (result.getStatus() != SecurityPriceSyncStatus.FAILED) {
                result.setLastSuccessAt(finishedAt);
            }
        }
        return snapshot();
    }

    /**
     * @return a copy of the current state of the run
     */
    public synchronized SecurityPriceSyncDTO snapshot() {
        final SecurityPriceSyncDTO copy = new SecurityPriceSyncDTO();
        copy.setStatus(result.getStatus());
        copy.setTrigger(result.getTrigger());
        copy.setProvider(result.getProvider());
        copy.setStartedAt(result.getStartedAt());
        copy.setFinishedAt(result.getFinishedAt());
        copy.setSecurities(result.getSecurities());
        copy.setSucceeded(result.getSucceeded());
        copy.setFailed(result.getFailed());
        copy.setLastSuccessAt(result.getLastSuccessAt());
        copy.setError(result.getError());
        result.getFailures().forEach(failure -> copy.getFailures().add(
                new SecurityPriceSyncFailureDTO(failure.getSecurityId(), failure.getTicker(),
                        failure.getMessage())));
        return copy;
    }
}
