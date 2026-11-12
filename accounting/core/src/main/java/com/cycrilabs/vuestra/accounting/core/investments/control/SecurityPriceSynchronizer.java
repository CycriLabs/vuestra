package com.cycrilabs.vuestra.accounting.core.investments.control;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Collectors;

import jakarta.annotation.PreDestroy;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.context.control.ActivateRequestContext;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.investments.entity.SecurityPriceSyncDTO;
import com.cycrilabs.vuestra.accounting.api.investments.entity.SecurityPriceSyncInProgressException;
import com.cycrilabs.vuestra.accounting.api.investments.entity.SecurityPriceSyncTrigger;
import com.cycrilabs.vuestra.accounting.api.investments.entity.SetProviderSecurityPriceDTO;
import com.cycrilabs.vuestra.accounting.api.marketdata.entity.QuoteDTO;
import com.cycrilabs.vuestra.accounting.api.marketdata.entity.SecurityFundamentalsDTO;
import com.cycrilabs.vuestra.accounting.core.marketdata.control.MarketDataMapper;
import com.cycrilabs.vuestra.accounting.core.marketdata.control.MarketDataProviders;
import com.cycrilabs.vuestra.integrations.marketdata.api.boundary.MarketDataProvider;
import com.cycrilabs.vuestra.integrations.marketdata.api.entity.SecurityMarketData;
import com.cycrilabs.vuestra.integrations.shared.entity.ProviderRateLimitException;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

import io.quarkus.logging.Log;

/**
 * Synchronizes the prices of securities with the configured market-data provider: the quote of
 * every security is stored as the price of its trading day by the rules of provider prices, so a
 * manual or newer price of that day is kept and no price is ever deleted. The key figures read
 * with the quote are stored as the latest snapshot of the security. Only one run is active
 * at a time; the guard and the result are kept per instance, so the application is expected to run
 * as a single instance.
 * <p>
 * A failing security does not stop the run; the provider limiting the request rate does, since
 * further requests would be rejected as well. Every attempt is recorded at the security.
 * <p>
 * A run executes on a thread of its own, outside of any transaction of its caller: the provider is
 * called over the network and must not hold a database transaction open, and every price is saved
 * in a transaction of its own.
 */
@RequiredArgsConstructor
@ApplicationScoped
public class SecurityPriceSynchronizer {
    private final MarketDataProviders providers;
    private final SecurityPriceSyncStore store;
    private final MarketDataMapper mapper;
    private final AtomicBoolean running = new AtomicBoolean();
    private final ExecutorService executor = Executors.newSingleThreadExecutor(
            Thread.ofPlatform().name("security-price-sync").daemon().factory());
    private volatile SecurityPriceSyncRun current;

    public boolean isRunning() {
        return running.get();
    }

    /**
     * The running or else the last finished run.
     */
    public Optional<SecurityPriceSyncDTO> current() {
        final SecurityPriceSyncRun run = current;
        return run == null ? Optional.empty() : Optional.of(run.snapshot());
    }

    /**
     * Starts the synchronization of the prices and returns at once. Failures of the provider or of
     * single securities are logged and reported in the result, which can be read with
     * {@link #current()}.
     *
     * @param securityIds the securities to synchronize; {@code null} for the securities of all
     *         {@link SecurityPriceSyncSelection selections}, e.g. the watched ones
     * @return the state of the started run
     * @throws com.cycrilabs.vuestra.accounting.api.marketdata.entity.MarketDataUnavailableException
     *         if market data is disabled
     * @throws SecurityPriceSyncInProgressException if another run is in progress
     */
    public SecurityPriceSyncDTO start(final SecurityPriceSyncTrigger trigger,
            final Collection<UUID> securityIds) {
        final MarketDataProvider provider = providers.require();
        if (!running.compareAndSet(false, true)) {
            throw new SecurityPriceSyncInProgressException();
        }
        final SecurityPriceSyncRun previous = current;
        final SecurityPriceSyncRun run = new SecurityPriceSyncRun(trigger, provider.id(),
                LocalDateTime.now(),
                previous == null ? null : previous.snapshot().getLastSuccessAt());
        current = run;
        final Set<UUID> requested = securityIds == null ? null : new LinkedHashSet<>(securityIds);
        try {
            executor.execute(() -> execute(run, provider, requested));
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
    void execute(final SecurityPriceSyncRun run, final MarketDataProvider provider,
            final Set<UUID> securityIds) {
        try {
            synchronize(run, provider, securityIds);
        } catch (final RuntimeException e) {
            Log.errorf(e, "Security-price synchronization with %s failed", provider.id());
            run.abort("Unexpected error: " + e.getMessage());
        } finally {
            log(run.finish(LocalDateTime.now()));
            running.set(false);
        }
    }

    /**
     * Synchronizes the prices of the securities one after the other.
     *
     * @param securityIds the securities to synchronize; {@code null} for the selected ones
     */
    void synchronize(final SecurityPriceSyncRun run, final MarketDataProvider provider,
            final Set<UUID> securityIds) {
        final Set<UUID> ids = securityIds == null ? store.selectedSecurityIds() : securityIds;
        run.securities(ids.size());
        final List<SecurityPriceSyncTarget> targets = store.targets(ids);
        final Set<UUID> found = targets.stream()
                .map(SecurityPriceSyncTarget::securityId)
                .collect(Collectors.toSet());
        ids.stream()
                .filter(id -> !found.contains(id))
                .forEach(id -> run.fail(id, null, "No security with given ID found"));

        for (int i = 0; i < targets.size(); i++) {
            final SecurityPriceSyncTarget target = targets.get(i);
            try {
                synchronize(run, provider, target);
            } catch (final ProviderRateLimitException e) {
                final int remaining = targets.size() - i - 1;
                Log.warnf("Stopped the security-price synchronization at %s: %s",
                        target.ticker(), e.getMessage());
                run.abort(e.getMessage() + "; the synchronization was stopped, " + remaining
                        + " securities were not synchronized");
                return;
            }
        }
    }

    /**
     * Synchronizes the price of a security and records the attempt.
     *
     * @throws ProviderRateLimitException if the provider limits the request rate
     */
    private void synchronize(final SecurityPriceSyncRun run, final MarketDataProvider provider,
            final SecurityPriceSyncTarget target) {
        final Instant attemptedAt = Instant.now();
        String error;
        try {
            final SecurityMarketData data = provider.marketData(target.identity());
            if (data.fundamentals() != null) {
                setFundamentals(target, mapper.toDTO(data.fundamentals()));
            }
            final QuoteDTO quote = Optional.ofNullable(data.quote())
                    .map(mapper::toDTO)
                    .orElseThrow(() -> new InvalidQuoteException(
                            provider.id() + " returned no price"));
            store.setPrice(target.securityId(), toPrice(quote, target, provider.id()));
            error = null;
        } catch (final ProviderRateLimitException e) {
            record(target, attemptedAt, e.getMessage());
            run.fail(target.securityId(), target.ticker(), e.getMessage());
            throw e;
        } catch (final InvalidQuoteException | DataNotFoundException e) {
            Log.warnf("The price of %s was not synchronized: %s", target.ticker(),
                    e.getMessage());
            error = e.getMessage();
        } catch (final RuntimeException e) {
            Log.errorf(e, "The price of %s could not be synchronized", target.ticker());
            error = e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage();
        }
        record(target, attemptedAt, error);
        if (error == null) {
            run.succeed();
        } else {
            run.fail(target.securityId(), target.ticker(), error);
        }
    }

    /**
     * Stores the key figures read with the price; a failure is logged and does not fail the
     * synchronization of the price.
     */
    private void setFundamentals(final SecurityPriceSyncTarget target,
            final SecurityFundamentalsDTO fundamentals) {
        try {
            store.setFundamentals(target.securityId(), fundamentals);
        } catch (final RuntimeException e) {
            Log.errorf(e, "The key figures of %s could not be stored", target.ticker());
        }
    }

    private void record(final SecurityPriceSyncTarget target, final Instant attemptedAt,
            final String error) {
        try {
            store.recordAttempt(target.securityId(), attemptedAt, error);
        } catch (final RuntimeException e) {
            Log.errorf(e, "The price synchronization of %s could not be recorded",
                    target.ticker());
        }
    }

    /**
     * The quote as price of its trading day.
     *
     * @throws InvalidQuoteException if the quote has no positive price, no date or time, or is
     *         not in the currency of the security
     */
    static SetProviderSecurityPriceDTO toPrice(final QuoteDTO quote,
            final SecurityPriceSyncTarget target, final String provider) {
        if (quote.getPrice() == null || quote.getPrice().compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidQuoteException(provider + " returned the invalid price "
                    + quote.getPrice());
        }
        if (quote.getPriceDate() == null || quote.getPriceTime() == null) {
            throw new InvalidQuoteException(provider + " returned a price without date or time");
        }
        if (!target.currency().equals(quote.getCurrency())) {
            throw new InvalidQuoteException(provider + " returned a price in "
                    + quote.getCurrency() + ", but the security is priced in "
                    + target.currency());
        }
        final SetProviderSecurityPriceDTO price = new SetProviderSecurityPriceDTO();
        price.setDate(quote.getPriceDate());
        price.setPrice(quote.getPrice());
        price.setPriceTime(quote.getPriceTime());
        price.setSource(provider);
        return price;
    }

    private static void log(final SecurityPriceSyncDTO result) {
        final String message = String.format(
                "%s security-price synchronization with %s: %s, securities %d, succeeded %d, "
                        + "failed %d", result.getTrigger(), result.getProvider(),
                result.getStatus(), Integer.valueOf(result.getSecurities()),
                Integer.valueOf(result.getSucceeded()), Integer.valueOf(result.getFailed()));
        switch (result.getStatus()) {
            case SUCCEEDED -> Log.info(message);
            case PARTIALLY_FAILED -> Log.warn(message + "; " + describe(result));
            default -> Log.error(message + "; " + describe(result));
        }
    }

    private static String describe(final SecurityPriceSyncDTO result) {
        final String failures = result.getFailures()
                .stream()
                .map(failure -> (failure.getTicker() == null
                                 ? failure.getSecurityId().toString()
                                 : failure.getTicker()) + ": " + failure.getMessage())
                .collect(Collectors.joining(", "));
        return result.getError() == null
               ? "failures: " + failures
               : "error: " + result.getError() + "; failures: " + failures;
    }

    /**
     * A quote that cannot be stored as price.
     */
    static class InvalidQuoteException extends RuntimeException {
        InvalidQuoteException(final String message) {
            super(message);
        }
    }
}
