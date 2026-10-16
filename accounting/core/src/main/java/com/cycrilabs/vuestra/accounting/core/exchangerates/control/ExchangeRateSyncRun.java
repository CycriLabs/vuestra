package com.cycrilabs.vuestra.accounting.core.exchangerates.control;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Set;
import java.util.TreeSet;

import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.ExchangeRateSyncDTO;
import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.ExchangeRateSyncStatus;
import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.ExchangeRateSyncTrigger;

/**
 * Counts the outcome of a synchronization run. The run is updated by the synchronizing thread
 * and can be read by others at any time.
 */
public final class ExchangeRateSyncRun {
    /**
     * Maximum number of error messages kept; further failures are only counted.
     */
    static final int MAX_ERRORS = 20;

    private final ExchangeRateSyncDTO result = new ExchangeRateSyncDTO();

    public ExchangeRateSyncRun(final ExchangeRateSyncTrigger trigger, final String provider,
            final LocalDate startDate, final LocalDate endDate, final LocalDateTime startedAt) {
        result.setStatus(ExchangeRateSyncStatus.RUNNING);
        result.setTrigger(trigger);
        result.setProvider(provider);
        result.setStartDate(startDate);
        result.setEndDate(endDate);
        result.setStartedAt(startedAt);
    }

    public synchronized void currencies(final String baseCurrency, final Set<String> currencies) {
        result.setBaseCurrency(baseCurrency);
        result.setCurrencies(new TreeSet<>(currencies));
    }

    public synchronized void retrieved(final int count) {
        result.setRetrieved(count);
    }

    public synchronized void record(final ExchangeRateSyncPolicy.Decision decision) {
        switch (decision) {
            case CREATE -> result.setCreated(result.getCreated() + 1);
            case UPDATE -> result.setUpdated(result.getUpdated() + 1);
            case KEEP_MANUAL, UNCHANGED -> result.setSkipped(result.getSkipped() + 1);
        }
    }

    /**
     * Counts a retrieved rate that was invalid or could not be saved.
     */
    public synchronized void fail(final String message) {
        result.setFailed(result.getFailed() + 1);
        addError(message);
    }

    /**
     * Marks the run as failed as a whole, e.g. because the provider could not be read.
     */
    public synchronized void abort(final String message) {
        result.setStatus(ExchangeRateSyncStatus.FAILED);
        addError(message);
    }

    /**
     * Finishes the run: it failed if it was aborted or no retrieved rate could be processed.
     *
     * @return a copy of the result
     */
    public synchronized ExchangeRateSyncDTO finish(final LocalDateTime finishedAt) {
        result.setFinishedAt(finishedAt);
        if (result.getStatus() == ExchangeRateSyncStatus.RUNNING) {
            if (result.getFailed() == 0) {
                result.setStatus(ExchangeRateSyncStatus.SUCCEEDED);
            } else if (result.getFailed() == result.getRetrieved()) {
                result.setStatus(ExchangeRateSyncStatus.FAILED);
            } else {
                result.setStatus(ExchangeRateSyncStatus.COMPLETED_WITH_ERRORS);
            }
        }
        return snapshot();
    }

    /**
     * @return a copy of the current state of the run
     */
    public synchronized ExchangeRateSyncDTO snapshot() {
        final ExchangeRateSyncDTO copy = new ExchangeRateSyncDTO();
        copy.setStatus(result.getStatus());
        copy.setTrigger(result.getTrigger());
        copy.setProvider(result.getProvider());
        copy.setBaseCurrency(result.getBaseCurrency());
        copy.setCurrencies(result.getCurrencies() == null
                           ? null
                           : new TreeSet<>(result.getCurrencies()));
        copy.setStartDate(result.getStartDate());
        copy.setEndDate(result.getEndDate());
        copy.setStartedAt(result.getStartedAt());
        copy.setFinishedAt(result.getFinishedAt());
        copy.setRetrieved(result.getRetrieved());
        copy.setCreated(result.getCreated());
        copy.setUpdated(result.getUpdated());
        copy.setSkipped(result.getSkipped());
        copy.setFailed(result.getFailed());
        copy.setErrors(new ArrayList<>(result.getErrors()));
        return copy;
    }

    private void addError(final String message) {
        if (result.getErrors().size() < MAX_ERRORS) {
            result.getErrors().add(message);
        }
    }
}
