package com.cycrilabs.vuestra.accounting.core.earnings.control;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.context.control.ActivateRequestContext;
import jakarta.inject.Inject;

import com.cycrilabs.vuestra.accounting.api.earnings.entity.EarningsEventDTO;
import com.cycrilabs.vuestra.accounting.api.earnings.entity.EarningsSyncDTO;
import com.cycrilabs.vuestra.accounting.api.earnings.entity.EarningsSyncInProgressException;
import com.cycrilabs.vuestra.accounting.api.earnings.entity.EarningsSyncTrigger;
import com.cycrilabs.vuestra.accounting.core.sync.control.SyncRunGate;
import com.cycrilabs.vuestra.integrations.earnings.api.boundary.EarningsDataProvider;
import com.cycrilabs.vuestra.integrations.shared.entity.ProviderRateLimitException;

import io.quarkus.logging.Log;

/**
 * Synchronizes the earnings of the {@link EarningsSyncSelection selected} securities, the watched
 * and the held ones, each once, with the configured earnings data provider: the events read are
 * stored by the rules of {@link EarningsMerge}, so stored events are updated but never deleted. Securities
 * synchronized successfully within the refresh interval are skipped unless the run is forced.
 * Only one run is active at a time; the guard and the result are kept per instance, so the
 * application is expected to run as a single instance.
 * <p>
 * A failing security does not stop the run, and its stored earnings are kept; an exhausted
 * request quota of the provider stops it, since further requests would be rejected as well, and
 * leaves the remaining securities to the next run. Every attempt is recorded per security.
 * <p>
 * A run executes in the thread of a batch job, outside of any transaction: the provider is
 * called over the network and must not hold a database transaction open, and the earnings of
 * every security are saved in a transaction of their own.
 */
@ApplicationScoped
public class EarningsSynchronizer {
    private final EarningsProviders providers;
    private final EarningsSyncStore store;
    private final EarningsSyncConfig config;
    private final EarningsEventMapper mapper;
    private final Clock clock;
    private final SyncRunGate<EarningsSyncRun> gate = new SyncRunGate<>();
    private volatile EarningsSyncRun current;

    @Inject
    public EarningsSynchronizer(final EarningsProviders providers, final EarningsSyncStore store,
            final EarningsSyncConfig config, final EarningsEventMapper mapper) {
        this(providers, store, config, mapper, Clock.systemDefaultZone());
    }

    EarningsSynchronizer(final EarningsProviders providers, final EarningsSyncStore store,
            final EarningsSyncConfig config, final EarningsEventMapper mapper, final Clock clock) {
        this.providers = providers;
        this.store = store;
        this.config = config;
        this.mapper = mapper;
        this.clock = clock;
    }

    public boolean isRunning() {
        return gate.isRunning();
    }

    /**
     * The running or else the last finished run since the start of the application.
     */
    public Optional<EarningsSyncDTO> current() {
        final EarningsSyncRun run = current;
        return run == null ? Optional.empty() : Optional.of(run.snapshot());
    }

    /**
     * Reserves a manual run that a batch job executes later with {@link #run}; the run is
     * reported as running at once.
     *
     * @param force whether securities synchronized within the refresh interval are synchronized
     *         as well
     * @return the state of the reserved run
     * @throws com.cycrilabs.vuestra.accounting.api.earnings.entity.EarningsDataUnavailableException
     *         if earnings data is disabled or the provider is not configured
     * @throws EarningsSyncInProgressException if another run is reserved or in progress
     */
    public EarningsSyncDTO reserve(final boolean force) {
        final EarningsDataProvider provider = providers.require();
        final EarningsSyncRun run = newRun(EarningsSyncTrigger.MANUAL, provider, force);
        if (!gate.tryReserve(run)) {
            throw new EarningsSyncInProgressException();
        }
        current = run;
        return run.snapshot();
    }

    /**
     * Ends the reserved run without executing it, e.g. because its batch job was not started.
     */
    public void release(final String reason) {
        gate.takeReserved().ifPresent(run -> {
            run.abort(reason);
            log(run.finish(LocalDateTime.now(clock)));
            gate.exit(run);
        });
    }

    /**
     * Executes a run in the calling thread, which must not be in a transaction, and returns its
     * result. A manual run takes the reserved run over, if there is one. Failures of the provider
     * or of single securities are logged and reported in the result.
     *
     * @param force whether securities synchronized within the refresh interval are synchronized
     *         as well
     * @throws com.cycrilabs.vuestra.accounting.api.earnings.entity.EarningsDataUnavailableException
     *         if earnings data is disabled or the provider is not configured
     * @throws EarningsSyncInProgressException if another run is in progress
     */
    public EarningsSyncDTO run(final EarningsSyncTrigger trigger, final boolean force) {
        EarningsSyncRun run = trigger == EarningsSyncTrigger.MANUAL
                ? gate.takeReserved().orElse(null)
                : null;
        final EarningsDataProvider provider;
        try {
            provider = providers.require();
        } catch (final RuntimeException e) {
            if (run != null) {
                run.abort(e.getMessage());
                log(run.finish(LocalDateTime.now(clock)));
                gate.exit(run);
            }
            throw e;
        }
        if (run == null) {
            final EarningsSyncRun created = newRun(trigger, provider, force);
            if (!gate.tryEnter(created)) {
                throw new EarningsSyncInProgressException();
            }
            current = created;
            run = created;
        }
        execute(run, provider, force);
        return run.snapshot();
    }

    private EarningsSyncRun newRun(final EarningsSyncTrigger trigger,
            final EarningsDataProvider provider,
            final boolean force) {
        return new EarningsSyncRun(trigger, provider.id(), force, LocalDateTime.now(clock),
                toLocal(store.lastSuccessAt()));
    }

    @ActivateRequestContext
    void execute(final EarningsSyncRun run, final EarningsDataProvider provider,
            final boolean force) {
        try {
            synchronize(run, provider, force);
        } catch (final RuntimeException e) {
            Log.errorf(e, "Earnings synchronization with %s failed", provider.id());
            run.abort("Unexpected error: " + e.getMessage());
        } finally {
            log(run.finish(LocalDateTime.now(clock)));
            gate.exit(run);
        }
    }

    /**
     * Synchronizes the earnings of the selected securities one after the other.
     */
    void synchronize(final EarningsSyncRun run, final EarningsDataProvider provider,
            final boolean force) {
        final List<EarningsSyncTarget> targets = store.targets(store.selectedSecurityIds());
        run.securities(targets.size());
        final LocalDate since = LocalDate.now(clock)
                .minusYears(config.historyYears())
                .withDayOfYear(1);
        final Instant refreshedAfter = Instant.now(clock).minus(config.refreshInterval());
        for (int i = 0; i < targets.size(); i++) {
            final EarningsSyncTarget target = targets.get(i);
            if (!force && target.lastSuccessAt() != null
                    && target.lastSuccessAt().isAfter(refreshedAfter)) {
                run.skip();
                continue;
            }
            try {
                synchronize(run, provider, target, since);
            } catch (final ProviderRateLimitException e) {
                final int remaining = targets.size() - i - 1;
                Log.warnf("Stopped the earnings synchronization at %s: %s", target.ticker(),
                        e.getMessage());
                run.abort(e.getMessage() + "; the synchronization was stopped, " + remaining
                        + " securities were not synchronized");
                return;
            }
        }
    }

    /**
     * Synchronizes the earnings of a security and records the attempt.
     *
     * @throws ProviderRateLimitException if the request quota of the provider is exhausted
     */
    private void synchronize(final EarningsSyncRun run, final EarningsDataProvider provider,
            final EarningsSyncTarget target, final LocalDate since) {
        final Instant attemptedAt = Instant.now(clock);
        try {
            final List<EarningsEventDTO> events = provider.earnings(target.identity(), since)
                    .stream()
                    .map(mapper::toDTO)
                    .filter(EarningsSynchronizer::isValid)
                    .toList();
            final EarningsSyncStore.Saved saved = store.save(target.securityId(), events,
                    provider.id(), attemptedAt);
            run.succeed(saved, toLocal(attemptedAt));
        } catch (final ProviderRateLimitException e) {
            recordFailure(target, attemptedAt, e.getMessage());
            run.fail(target.securityId(), target.ticker(), e.getMessage());
            throw e;
        } catch (final RuntimeException e) {
            Log.errorf(e, "The earnings of %s could not be synchronized", target.ticker());
            final String error = e.getMessage() == null
                                 ? e.getClass().getSimpleName()
                                 : e.getMessage();
            recordFailure(target, attemptedAt, error);
            run.fail(target.securityId(), target.ticker(), error);
        }
    }

    private static boolean isValid(final EarningsEventDTO event) {
        final boolean valid = event.getAnnouncementDate() != null && event.getStatus() != null
                && event.getAnnouncementTiming() != null
                && (event.getFiscalQuarter() == null
                || event.getFiscalQuarter() >= 1 && event.getFiscalQuarter() <= 4);
        if (!valid) {
            Log.warnf("Skipped the invalid earnings announced on %s for %s",
                    event.getAnnouncementDate(), event.fiscalPeriod());
        }
        return valid;
    }

    private void recordFailure(final EarningsSyncTarget target, final Instant attemptedAt,
            final String error) {
        try {
            store.recordFailure(target.securityId(), attemptedAt, error);
        } catch (final RuntimeException e) {
            Log.errorf(e, "The earnings synchronization of %s could not be recorded",
                    target.ticker());
        }
    }

    private LocalDateTime toLocal(final Instant instant) {
        return instant == null ? null : LocalDateTime.ofInstant(instant, clock.getZone());
    }

    private static void log(final EarningsSyncDTO result) {
        final String message = String.format(
                "%s earnings synchronization with %s: %s, securities %d, succeeded %d, skipped "
                        + "%d, failed %d, events created %d, updated %d", result.getTrigger(),
                result.getProvider(), result.getStatus(),
                Integer.valueOf(result.getSecurities()), Integer.valueOf(result.getSucceeded()),
                Integer.valueOf(result.getSkipped()), Integer.valueOf(result.getFailed()),
                Integer.valueOf(result.getCreated()), Integer.valueOf(result.getUpdated()));
        switch (result.getStatus()) {
            case SUCCEEDED -> Log.info(message);
            case PARTIALLY_FAILED -> Log.warn(message + "; " + describe(result));
            default -> Log.error(message + "; " + describe(result));
        }
    }

    private static String describe(final EarningsSyncDTO result) {
        final String failures = result.getFailures()
                .stream()
                .map(failure -> failure.getTicker() + ": " + failure.getMessage())
                .collect(Collectors.joining(", "));
        return result.getError() == null
               ? "failures: " + failures
               : "error: " + result.getError() + "; failures: " + failures;
    }
}
