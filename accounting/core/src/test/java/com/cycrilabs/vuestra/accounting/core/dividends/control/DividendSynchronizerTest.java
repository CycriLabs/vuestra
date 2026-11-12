package com.cycrilabs.vuestra.accounting.core.dividends.control;

import static com.cycrilabs.vuestra.accounting.core.dividends.control.InMemoryDividendDataProvider.event;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.accounting.api.dividends.entity.DividendEventDTO;
import com.cycrilabs.vuestra.accounting.api.dividends.entity.DividendStatus;
import com.cycrilabs.vuestra.accounting.api.dividends.entity.DividendSyncDTO;
import com.cycrilabs.vuestra.accounting.api.dividends.entity.DividendSyncFailureDTO;
import com.cycrilabs.vuestra.accounting.api.dividends.entity.DividendSyncStatus;
import com.cycrilabs.vuestra.accounting.api.dividends.entity.DividendSyncTrigger;
import com.cycrilabs.vuestra.integrations.dividends.api.entity.DividendEvent;
import com.cycrilabs.vuestra.integrations.shared.entity.InstrumentIdentity;
import com.cycrilabs.vuestra.integrations.shared.entity.ProviderRateLimitException;
import com.cycrilabs.vuestra.integrations.shared.entity.ProviderUnavailableException;

class DividendSynchronizerTest {
    private static final Instant NOW = Instant.parse("2026-10-25T06:00:00Z");
    private static final LocalDateTime STARTED = LocalDateTime.of(2026, 10, 25, 6, 0);

    private final InMemoryDividendDataProvider provider = new InMemoryDividendDataProvider();
    private final FakeStore store = new FakeStore();
    private final DividendSynchronizer synchronizer = new DividendSynchronizer(null, store,
            new FakeConfig(), new DividendEventMapperImpl(), Clock.fixed(NOW, ZoneOffset.UTC));

    private DividendSyncDTO synchronize(final boolean force) {
        final DividendSyncRun run = new DividendSyncRun(DividendSyncTrigger.MANUAL,
                InMemoryDividendDataProvider.ID, force, STARTED, null);
        synchronizer.synchronize(run, provider, force);
        return run.finish(STARTED.plusSeconds(5));
    }

    private static DividendEvent paid(final String exDate, final String amount) {
        final LocalDate date = LocalDate.parse(exDate);
        return event(date, date.plusDays(4), amount, DividendStatus.PAID);
    }

    @Test
    void storesTheDividendsOfTheSelectedSecuritiesSinceTheHistoryStart() {
        final DividendSyncTarget alv = store.add("ALV", null);
        final DividendSyncTarget ibm = store.add("IBM", null);
        provider.add("ALV", paid("2022-05-05", "11.40"))
                .add("ALV", paid("2026-05-07", "15.40"))
                .add("IBM", paid("2026-08-10", "1.69"))
                .add("IBM", event(LocalDate.of(2026, 11, 10), LocalDate.of(2026, 12, 10), "1.69",
                        DividendStatus.ANNOUNCED));

        final DividendSyncDTO result = synchronize(false);

        assertThat(result.getStatus()).isEqualTo(DividendSyncStatus.SUCCEEDED);
        assertThat(result.getSecurities()).isEqualTo(2);
        assertThat(result.getSucceeded()).isEqualTo(2);
        assertThat(result.getCreated()).isEqualTo(3);
        assertThat(result.getLastSuccessAt()).isEqualTo(LocalDateTime.of(2026, 10, 25, 6, 0));
        assertThat(provider.requests).extracting(Map.Entry::getValue)
                .containsOnly(LocalDate.of(2023, 1, 1));
        assertThat(store.events.get(alv.securityId()).keySet())
                .containsExactly(LocalDate.of(2026, 5, 7));
        assertThat(store.events.get(ibm.securityId()).values())
                .extracting(DividendEventDTO::getStatus)
                .containsExactly(DividendStatus.PAID, DividendStatus.ANNOUNCED);
        assertThat(store.attempts.get(alv.securityId())).isEqualTo(Optional.empty());
    }

    @Test
    void skipsSecuritiesSynchronizedWithinTheRefreshInterval() {
        store.add("ALV", NOW.minus(Duration.ofHours(3)));
        final DividendSyncTarget ibm = store.add("IBM", NOW.minus(Duration.ofDays(2)));
        provider.add("IBM", paid("2026-08-10", "1.69"));

        final DividendSyncDTO result = synchronize(false);

        assertThat(result.getStatus()).isEqualTo(DividendSyncStatus.SUCCEEDED);
        assertThat(result.getSkipped()).isEqualTo(1);
        assertThat(result.getSucceeded()).isEqualTo(1);
        assertThat(provider.requests).extracting(Map.Entry::getKey).containsExactly("IBM");
        assertThat(store.events.get(ibm.securityId())).hasSize(1);
    }

    @Test
    void aForcedRunIgnoresTheRefreshInterval() {
        store.add("ALV", NOW.minus(Duration.ofHours(3)));

        final DividendSyncDTO result = synchronize(true);

        assertThat(result.getSkipped()).isZero();
        assertThat(result.getSucceeded()).isEqualTo(1);
        assertThat(result.isForce()).isTrue();
        assertThat(provider.requests).extracting(Map.Entry::getKey).containsExactly("ALV");
    }

    @Test
    void recordsAFailingSecurityAndContinuesWithTheOthers() {
        final DividendSyncTarget alv = store.add("ALV", null);
        store.add("IBM", null);
        provider.failures.put("ALV", new ProviderUnavailableException("provider down"));
        provider.add("IBM", paid("2026-08-10", "1.69"));

        final DividendSyncDTO result = synchronize(false);

        assertThat(result.getStatus()).isEqualTo(DividendSyncStatus.PARTIALLY_FAILED);
        assertThat(result.getFailed()).isEqualTo(1);
        assertThat(result.getSucceeded()).isEqualTo(1);
        assertThat(result.getFailures())
                .extracting(DividendSyncFailureDTO::getSecurityId,
                        DividendSyncFailureDTO::getTicker, DividendSyncFailureDTO::getMessage)
                .containsExactly(tuple(alv.securityId(), "ALV", "provider down"));
        assertThat(store.attempts.get(alv.securityId())).contains("provider down");
    }

    @Test
    void keepsTheStoredDividendsOnFailure() {
        final DividendSyncTarget alv = store.add("ALV", null);
        provider.add("ALV", paid("2026-05-07", "15.40"));
        synchronize(false);
        provider.failures.put("ALV", new ProviderUnavailableException("provider down"));

        final DividendSyncDTO result = synchronize(true);

        assertThat(result.getStatus()).isEqualTo(DividendSyncStatus.FAILED);
        assertThat(store.events.get(alv.securityId())).containsKey(LocalDate.of(2026, 5, 7));
    }

    @Test
    void stopsTheRunWhenTheQuotaIsExhausted() {
        store.add("ALV", null);
        final DividendSyncTarget bmw = store.add("BMW", null);
        store.add("IBM", null);
        provider.failures.put("BMW", new ProviderRateLimitException("25 requests per day"));

        final DividendSyncDTO result = synchronize(false);

        assertThat(result.getStatus()).isEqualTo(DividendSyncStatus.PARTIALLY_FAILED);
        assertThat(result.getSucceeded()).isEqualTo(1);
        assertThat(result.getFailed()).isEqualTo(1);
        assertThat(result.getError()).isEqualTo("25 requests per day; the synchronization was "
                + "stopped, 1 securities were not synchronized");
        assertThat(provider.requests).extracting(Map.Entry::getKey)
                .containsExactly("ALV", "BMW");
        assertThat(store.attempts.get(bmw.securityId())).contains("25 requests per day");
    }

    @Test
    void failsIfTheQuotaIsExhaustedAtTheFirstSecurity() {
        store.add("ALV", null);
        provider.failures.put("ALV", new ProviderRateLimitException("25 requests per day"));

        assertThat(synchronize(false).getStatus()).isEqualTo(DividendSyncStatus.FAILED);
    }

    @Test
    void skipsInvalidEvents() {
        final DividendSyncTarget alv = store.add("ALV", null);
        provider.add("ALV", event(LocalDate.of(2026, 5, 7), null, "0", DividendStatus.PAID))
                .add("ALV", paid("2026-06-07", "1.00"));

        synchronize(false);

        assertThat(store.events.get(alv.securityId()).keySet())
                .containsExactly(LocalDate.of(2026, 6, 7));
    }

    @Test
    void succeedsWithoutSecurities() {
        final DividendSyncDTO result = synchronize(false);

        assertThat(result.getStatus()).isEqualTo(DividendSyncStatus.SUCCEEDED);
        assertThat(result.getSecurities()).isZero();
    }

    private static final class FakeConfig implements DividendSyncConfig {
        @Override
        public String cron() {
            return DEFAULT_CRON;
        }

        @Override
        public String timeZone() {
            return DEFAULT_TIME_ZONE;
        }

        @Override
        public Duration refreshInterval() {
            return Duration.ofDays(1);
        }

        @Override
        public int historyYears() {
            return 3;
        }
    }

    private static final class FakeStore extends DividendSyncStore {
        private final Map<UUID, DividendSyncTarget> securities = new LinkedHashMap<>();
        /**
         * Stored events by security and ex date.
         */
        private final Map<UUID, Map<LocalDate, DividendEventDTO>> events = new HashMap<>();
        /**
         * Recorded attempts by security; the error is empty if the attempt succeeded.
         */
        private final Map<UUID, Optional<String>> attempts = new HashMap<>();

        private FakeStore() {
            super(null, null);
        }

        private DividendSyncTarget add(final String ticker, final Instant lastSuccessAt) {
            final DividendSyncTarget target = new DividendSyncTarget(UUID.randomUUID(), ticker,
                    new InstrumentIdentity(ticker, null, null), lastSuccessAt);
            securities.put(target.securityId(), target);
            return target;
        }

        @Override
        public Set<UUID> selectedSecurityIds() {
            return securities.keySet();
        }

        @Override
        public List<DividendSyncTarget> targets(final Collection<UUID> securityIds) {
            return new ArrayList<>(securityIds.stream().map(securities::get).toList());
        }

        @Override
        public Instant lastSuccessAt() {
            return null;
        }

        @Override
        public Saved save(final UUID securityId, final List<DividendEventDTO> read,
                final String provider, final Instant retrievedAt) {
            final Map<LocalDate, DividendEventDTO> stored =
                    events.computeIfAbsent(securityId, id -> new TreeMap<>());
            int created = 0;
            for (final DividendEventDTO event : read) {
                if (stored.put(event.getExDate(), event) == null) {
                    created++;
                }
            }
            attempts.put(securityId, Optional.empty());
            return new Saved(created, read.size() - created);
        }

        @Override
        public void recordFailure(final UUID securityId, final Instant attemptedAt,
                final String error) {
            attempts.put(securityId, Optional.of(error));
        }
    }
}
