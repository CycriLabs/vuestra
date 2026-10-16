package com.cycrilabs.vuestra.accounting.core.exchangerates.control;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.ExchangeRateSyncDTO;
import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.ExchangeRateSyncStatus;
import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.ExchangeRateSyncTrigger;
import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.SetExchangeRateDTO;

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
    /**
     * Whether some currencies have no rates.
     */
    private boolean incomplete;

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

    /**
     * Counts the retrieved rates. If the range up to the latest date the provider has published
     * rates for has a weekday, every currency must have a rate: the run is aborted if there is
     * none at all and an error is added for every currency without rates. Without a reported
     * latest date, the whole range is checked.
     */
    public synchronized void retrieved(final ExchangeRateProvider.Rates retrieved) {
        final List<SetExchangeRateDTO> rates = retrieved.rates();
        result.setRetrieved(rates.size());
        final LocalDate endDate = retrieved.latestDate() == null
                                  || retrieved.latestDate().isAfter(result.getEndDate())
                                  ? result.getEndDate()
                                  : retrieved.latestDate();
        if (!hasWeekday(result.getStartDate(), endDate)) {
            return;
        }
        final String range = " from " + result.getStartDate() + " to " + endDate;
        if (rates.isEmpty()) {
            abort("No exchange rates of " + result.getBaseCurrency() + " to "
                    + result.getCurrencies() + range + " were returned by "
                    + result.getProvider()
                    + "; check the server URL of the provider and the currencies");
            return;
        }
        final Set<String> missing = new TreeSet<>(result.getCurrencies());
        rates.forEach(rate -> missing.remove(rate.getToCurrency()));
        for (final String currency : missing) {
            incomplete = true;
            addError("No exchange rates of " + result.getBaseCurrency() + " to " + currency
                    + range + " were returned; check whether " + result.getProvider()
                    + " supports " + currency);
        }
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
     * Finishes the run: it failed if it was aborted or no retrieved rate could be processed and
     * completed with errors if some rates failed or some currencies have no rates.
     *
     * @return a copy of the result
     */
    public synchronized ExchangeRateSyncDTO finish(final LocalDateTime finishedAt) {
        result.setFinishedAt(finishedAt);
        if (result.getStatus() == ExchangeRateSyncStatus.RUNNING) {
            if (result.getFailed() == 0 && !incomplete) {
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

    private static boolean hasWeekday(final LocalDate startDate, final LocalDate endDate) {
        for (LocalDate date = startDate; !date.isAfter(endDate); date = date.plusDays(1)) {
            if (date.getDayOfWeek() != DayOfWeek.SATURDAY
                    && date.getDayOfWeek() != DayOfWeek.SUNDAY) {
                return true;
            }
        }
        return false;
    }

    private void addError(final String message) {
        if (result.getErrors().size() < MAX_ERRORS) {
            result.getErrors().add(message);
        }
    }
}
