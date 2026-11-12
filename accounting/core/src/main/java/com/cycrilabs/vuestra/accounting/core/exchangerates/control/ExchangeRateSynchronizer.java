package com.cycrilabs.vuestra.accounting.core.exchangerates.control;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Collectors;

import jakarta.annotation.PreDestroy;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.context.control.ActivateRequestContext;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.ExchangeRateSyncDTO;
import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.ExchangeRateSyncInProgressException;
import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.ExchangeRateSyncTrigger;
import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.InvalidExchangeRateException;
import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.SetExchangeRateDTO;
import com.cycrilabs.vuestra.accounting.core.reporting.control.ReportingConfig;
import com.cycrilabs.vuestra.integrations.exchangerates.api.boundary.ExchangeRateProvider;
import com.cycrilabs.vuestra.integrations.shared.entity.ProviderUnavailableException;

import io.quarkus.logging.Log;

/**
 * Synchronizes the exchange rates with the configured provider. Only one run is active at a
 * time; scheduled and manual runs share the guard. The guard and the result are kept per
 * instance, so the application is expected to run as a single instance.
 * <p>
 * A run executes on a thread of its own, outside of any transaction of its caller, e.g. of a
 * process: the provider is called over the network and must not hold a database transaction
 * open, every rate is saved in a transaction of its own, and a failure must not roll back the
 * caller.
 */
@RequiredArgsConstructor
@ApplicationScoped
public class ExchangeRateSynchronizer {
    private final ExchangeRateSyncConfig config;
    private final ReportingConfig reportingConfig;
    private final ExchangeRateProviders providers;
    private final ExchangeRateSyncStore store;
    private final Validator validator;
    private final ExchangeRateMapper mapper;
    private final AtomicBoolean running = new AtomicBoolean();
    private final ExecutorService executor = Executors.newSingleThreadExecutor(
            Thread.ofPlatform().name("exchange-rate-sync").daemon().factory());
    private volatile ExchangeRateSyncRun current;

    /**
     * The start date of a run that covers the configured look-back window up to the end date.
     */
    public LocalDate defaultStartDate(final LocalDate endDate) {
        return endDate.minusDays(config.lookBackDays());
    }

    public boolean isRunning() {
        return running.get();
    }

    /**
     * The running or else the last finished run.
     */
    public Optional<ExchangeRateSyncDTO> current() {
        final ExchangeRateSyncRun run = current;
        return run == null ? Optional.empty() : Optional.of(run.snapshot());
    }

    /**
     * Starts the synchronization of the rates of the date range, both days included, and returns
     * at once. Failures of the provider or of single rates are logged and reported in the result,
     * which can be read with {@link #current()}.
     *
     * @return the state of the started run
     * @throws com.cycrilabs.vuestra.accounting.api.exchangerates.entity.ExchangeRateSyncUnavailableException
     *         if the synchronization is disabled
     * @throws ExchangeRateSyncInProgressException if another run is in progress
     */
    public ExchangeRateSyncDTO start(final ExchangeRateSyncTrigger trigger,
            final LocalDate startDate, final LocalDate endDate) {
        final ExchangeRateProvider provider = providers.require();
        if (!running.compareAndSet(false, true)) {
            throw new ExchangeRateSyncInProgressException();
        }
        final ExchangeRateSyncRun run = new ExchangeRateSyncRun(trigger, provider.id(),
                startDate, endDate, LocalDateTime.now());
        current = run;
        try {
            executor.execute(() -> execute(run, provider, startDate, endDate));
        } catch (final RejectedExecutionException e) {
            run.abort("The synchronization could not be started: " + e.getMessage());
            run.finish(LocalDateTime.now());
            running.set(false);
            throw e;
        }
        return run.snapshot();
    }

    @PreDestroy
    void shutdown() {
        executor.shutdownNow();
    }

    @ActivateRequestContext
    void execute(final ExchangeRateSyncRun run, final ExchangeRateProvider provider,
            final LocalDate startDate, final LocalDate endDate) {
        try {
            synchronize(run, provider, startDate, endDate);
        } catch (final ProviderUnavailableException e) {
            Log.errorf(e, "Exchange rates could not be read from %s", provider.id());
            run.abort(e.getMessage());
        } catch (final RuntimeException e) {
            Log.errorf(e, "Exchange-rate synchronization with %s failed", provider.id());
            run.abort("Unexpected error: " + e.getMessage());
        } finally {
            log(run.finish(LocalDateTime.now()));
            running.set(false);
        }
    }

    private void synchronize(final ExchangeRateSyncRun run, final ExchangeRateProvider provider,
            final LocalDate startDate, final LocalDate endDate) {
        final String baseCurrency = config.baseCurrency().orElseGet(reportingConfig::currency);
        final Set<String> currencies = config.currencies()
                .orElseGet(store::currenciesInUse)
                .stream()
                .map(String::trim)
                .collect(Collectors.toCollection(TreeSet::new));
        currencies.remove(baseCurrency);
        run.currencies(baseCurrency, currencies);
        if (currencies.isEmpty()) {
            Log.infof("No currencies besides %s to synchronize exchange rates for",
                    baseCurrency);
            return;
        }

        final ExchangeRateProvider.Rates retrieved =
                provider.rates(baseCurrency, currencies, startDate, endDate);
        run.retrieved(retrieved, LocalDate.now(), config.maxPublicationGapWeekdays());
        final List<SetExchangeRateDTO> rates = retrieved.rates()
                .stream()
                .map(mapper::toDTO)
                .toList();
        for (final SetExchangeRateDTO rate : rates) {
            final String violation = validate(rate);
            if (violation != null) {
                Log.warnf("Skipped the invalid exchange rate %s: %s", describe(rate), violation);
                run.fail(describe(rate) + ": " + violation);
                continue;
            }
            try {
                run.record(store.apply(rate));
            } catch (final RuntimeException e) {
                Log.errorf(e, "The exchange rate %s could not be saved", describe(rate));
                run.fail(describe(rate) + ": could not be saved: " + e.getMessage());
            }
        }
    }

    /**
     * @return the violated rules of the rate; {@code null} if it is valid
     */
    private String validate(final SetExchangeRateDTO rate) {
        final Set<ConstraintViolation<SetExchangeRateDTO>> violations = validator.validate(rate);
        if (!violations.isEmpty()) {
            return violations.stream()
                    .map(violation -> violation.getPropertyPath() + " " + violation.getMessage())
                    .sorted()
                    .collect(Collectors.joining(", "));
        }
        try {
            ExchangeRateValidator.validate(rate);
            return null;
        } catch (final InvalidExchangeRateException e) {
            return e.getMessage();
        }
    }

    private static String describe(final SetExchangeRateDTO rate) {
        return rate.getFromCurrency() + "/" + rate.getToCurrency() + " on " + rate.getDate();
    }

    private static void log(final ExchangeRateSyncDTO result) {
        final String message = String.format(
                "%s exchange-rate synchronization with %s for %s to %s from %s to %s: %s, "
                        + "retrieved %d, created %d, updated %d, skipped %d, failed %d",
                result.getTrigger(), result.getProvider(), result.getBaseCurrency(),
                result.getCurrencies(), result.getStartDate(), result.getEndDate(),
                result.getStatus(), Integer.valueOf(result.getRetrieved()),
                Integer.valueOf(result.getCreated()), Integer.valueOf(result.getUpdated()),
                Integer.valueOf(result.getSkipped()), Integer.valueOf(result.getFailed()));
        switch (result.getStatus()) {
            case SUCCEEDED -> Log.info(message);
            case COMPLETED_WITH_ERRORS -> Log.warn(message + "; errors: " + result.getErrors());
            default -> Log.error(message + "; errors: " + result.getErrors());
        }
    }
}
