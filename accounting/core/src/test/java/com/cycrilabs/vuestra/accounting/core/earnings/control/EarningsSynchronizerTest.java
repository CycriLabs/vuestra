package com.cycrilabs.vuestra.accounting.core.earnings.control;

import static com.cycrilabs.vuestra.accounting.core.earnings.control.InMemoryEarningsDataProvider.event;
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
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.accounting.api.earnings.entity.EarningsEventDTO;
import com.cycrilabs.vuestra.accounting.api.earnings.entity.EarningsEventStatus;
import com.cycrilabs.vuestra.accounting.api.earnings.entity.EarningsSyncDTO;
import com.cycrilabs.vuestra.accounting.api.earnings.entity.EarningsSyncFailureDTO;
import com.cycrilabs.vuestra.accounting.api.earnings.entity.EarningsSyncStatus;
import com.cycrilabs.vuestra.accounting.api.earnings.entity.EarningsSyncTrigger;
import com.cycrilabs.vuestra.integrations.earnings.api.entity.EarningsEvent;
import com.cycrilabs.vuestra.integrations.shared.entity.InstrumentIdentity;
import com.cycrilabs.vuestra.integrations.shared.entity.ProviderRateLimitException;
import com.cycrilabs.vuestra.integrations.shared.entity.ProviderUnavailableException;

class EarningsSynchronizerTest {
    private static final Instant NOW = Instant.parse("2026-10-26T06:30:00Z");
    private static final LocalDateTime STARTED = LocalDateTime.of(2026, 10, 26, 6, 30);

    private final InMemoryEarningsDataProvider provider = new InMemoryEarningsDataProvider();
    private final FakeStore store = new FakeStore();
    private final EarningsSynchronizer synchronizer = new EarningsSynchronizer(null, store,
            new FakeConfig(), new EarningsEventMapperImpl(), Clock.fixed(NOW, ZoneOffset.UTC));

    private EarningsSyncDTO synchronize(final boolean force) {
        final EarningsSyncRun run = new EarningsSyncRun(EarningsSyncTrigger.MANUAL,
                InMemoryEarningsDataProvider.ID, force, STARTED, null);
        synchronizer.synchronize(run, provider, force);
        return run.finish(STARTED.plusSeconds(5));
    }

    private static EarningsEvent reported(final String announced, final String eps) {
        final LocalDate date = LocalDate.parse(announced);
        return event(date.minusDays(25), date, eps, eps);
    }

    @Test
    void storesTheEarningsOfTheSelectedSecuritiesSinceTheHistoryStart() {
        final EarningsSyncTarget ibm = store.add("IBM", null);
        final EarningsSyncTarget sap = store.add("SAP", null);
        provider.add("IBM", reported("2022-10-19", "1.81"))
                .add("IBM", reported("2026-10-21", "2.95"))
                .add("IBM", event(LocalDate.of(2026, 12, 31), LocalDate.of(2027, 1, 27), "4.31",
                        null))
                .add("SAP", reported("2026-10-22", "1.78"));

        final EarningsSyncDTO result = synchronize(false);

        assertThat(result.getStatus()).isEqualTo(EarningsSyncStatus.SUCCEEDED);
        assertThat(result.getSecurities()).isEqualTo(2);
        assertThat(result.getSucceeded()).isEqualTo(2);
        assertThat(result.getCreated()).isEqualTo(3);
        assertThat(result.getLastSuccessAt()).isEqualTo(LocalDateTime.of(2026, 10, 26, 6, 30));
        assertThat(provider.requests).extracting(Map.Entry::getValue)
                .containsOnly(LocalDate.of(2023, 1, 1));
        assertThat(store.events.get(ibm.securityId()).values())
                .extracting(EarningsEventDTO::getStatus)
                .containsExactly(EarningsEventStatus.REPORTED, EarningsEventStatus.UPCOMING);
        assertThat(store.events.get(sap.securityId())).hasSize(1);
        assertThat(store.attempts.get(ibm.securityId())).isEqualTo(Optional.empty());
    }

    @Test
    void synchronizesASecuritySelectedTwiceOnce() {
        final EarningsSyncTarget ibm = store.add("IBM", null);
        store.selections.add(ibm.securityId());

        final EarningsSyncDTO result = synchronize(false);

        assertThat(result.getSecurities()).isEqualTo(1);
        assertThat(provider.requests).extracting(Map.Entry::getKey).containsExactly("IBM");
    }

    @Test
    void skipsSecuritiesSynchronizedWithinTheRefreshInterval() {
        store.add("IBM", NOW.minus(Duration.ofHours(3)));
        final EarningsSyncTarget sap = store.add("SAP", NOW.minus(Duration.ofDays(2)));
        provider.add("SAP", reported("2026-10-22", "1.78"));

        final EarningsSyncDTO result = synchronize(false);

        assertThat(result.getStatus()).isEqualTo(EarningsSyncStatus.SUCCEEDED);
        assertThat(result.getSkipped()).isEqualTo(1);
        assertThat(result.getSucceeded()).isEqualTo(1);
        assertThat(provider.requests).extracting(Map.Entry::getKey).containsExactly("SAP");
        assertThat(store.events.get(sap.securityId())).hasSize(1);
    }

    @Test
    void aForcedRunIgnoresTheRefreshInterval() {
        store.add("IBM", NOW.minus(Duration.ofHours(3)));

        final EarningsSyncDTO result = synchronize(true);

        assertThat(result.getSkipped()).isZero();
        assertThat(result.getSucceeded()).isEqualTo(1);
        assertThat(result.isForce()).isTrue();
        assertThat(provider.requests).extracting(Map.Entry::getKey).containsExactly("IBM");
    }

    @Test
    void recordsAFailingSecurityAndContinuesWithTheOthers() {
        final EarningsSyncTarget ibm = store.add("IBM", null);
        store.add("SAP", null);
        provider.failures.put("IBM", new ProviderUnavailableException("provider down"));
        provider.add("SAP", reported("2026-10-22", "1.78"));

        final EarningsSyncDTO result = synchronize(false);

        assertThat(result.getStatus()).isEqualTo(EarningsSyncStatus.PARTIALLY_FAILED);
        assertThat(result.getFailed()).isEqualTo(1);
        assertThat(result.getSucceeded()).isEqualTo(1);
        assertThat(result.getFailures())
                .extracting(EarningsSyncFailureDTO::getSecurityId,
                        EarningsSyncFailureDTO::getTicker, EarningsSyncFailureDTO::getMessage)
                .containsExactly(tuple(ibm.securityId(), "IBM", "provider down"));
        assertThat(store.attempts.get(ibm.securityId())).contains("provider down");
    }

    @Test
    void keepsTheStoredEarningsOnFailure() {
        final EarningsSyncTarget ibm = store.add("IBM", null);
        provider.add("IBM", reported("2026-10-21", "2.95"));
        synchronize(false);
        provider.failures.put("IBM", new ProviderUnavailableException("provider down"));

        final EarningsSyncDTO result = synchronize(true);

        assertThat(result.getStatus()).isEqualTo(EarningsSyncStatus.FAILED);
        assertThat(store.events.get(ibm.securityId())).containsKey(LocalDate.of(2026, 10, 21));
    }

    @Test
    void stopsTheRunWhenTheQuotaIsExhausted() {
        store.add("IBM", null);
        final EarningsSyncTarget msft = store.add("MSFT", null);
        store.add("SAP", null);
        provider.failures.put("MSFT", new ProviderRateLimitException("25 requests per day"));

        final EarningsSyncDTO result = synchronize(false);

        assertThat(result.getStatus()).isEqualTo(EarningsSyncStatus.PARTIALLY_FAILED);
        assertThat(result.getSucceeded()).isEqualTo(1);
        assertThat(result.getFailed()).isEqualTo(1);
        assertThat(result.getError()).isEqualTo("25 requests per day; the synchronization was "
                + "stopped, 1 securities were not synchronized");
        assertThat(provider.requests).extracting(Map.Entry::getKey)
                .containsExactly("IBM", "MSFT");
        assertThat(store.attempts.get(msft.securityId())).contains("25 requests per day");
    }

    @Test
    void failsIfTheQuotaIsExhaustedAtTheFirstSecurity() {
        store.add("IBM", null);
        provider.failures.put("IBM", new ProviderRateLimitException("25 requests per day"));

        assertThat(synchronize(false).getStatus()).isEqualTo(EarningsSyncStatus.FAILED);
    }

    @Test
    void skipsInvalidEvents() {
        final EarningsSyncTarget ibm = store.add("IBM", null);
        final EarningsEvent withoutStatus = reported("2026-07-22", "2.93");
        withoutStatus.setStatus(null);
        final EarningsEvent invalidQuarter = reported("2026-04-22", "1.91");
        invalidQuarter.setFiscalQuarter(5);
        provider.add("IBM", withoutStatus)
                .add("IBM", invalidQuarter)
                .add("IBM", reported("2026-10-21", "2.95"));

        synchronize(false);

        assertThat(store.events.get(ibm.securityId()).keySet())
                .containsExactly(LocalDate.of(2026, 10, 21));
    }

    @Test
    void succeedsWithoutSecurities() {
        final EarningsSyncDTO result = synchronize(false);

        assertThat(result.getStatus()).isEqualTo(EarningsSyncStatus.SUCCEEDED);
        assertThat(result.getSecurities()).isZero();
    }

    private static final class FakeConfig implements EarningsSyncConfig {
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

    private static final class FakeStore extends EarningsSyncStore {
        private final Map<UUID, EarningsSyncTarget> securities = new LinkedHashMap<>();
        /**
         * Security ids as answered by the selections, with duplicates.
         */
        private final List<UUID> selections = new ArrayList<>();
        /**
         * Stored events by security and announcement date.
         */
        private final Map<UUID, Map<LocalDate, EarningsEventDTO>> events = new HashMap<>();
        /**
         * Recorded attempts by security; the error is empty if the attempt succeeded.
         */
        private final Map<UUID, Optional<String>> attempts = new HashMap<>();

        private FakeStore() {
            super(null, null);
        }

        private EarningsSyncTarget add(final String ticker, final Instant lastSuccessAt) {
            final EarningsSyncTarget target = new EarningsSyncTarget(UUID.randomUUID(), ticker,
                    new InstrumentIdentity(ticker, null, null), lastSuccessAt);
            securities.put(target.securityId(), target);
            selections.add(target.securityId());
            return target;
        }

        @Override
        public Set<UUID> selectedSecurityIds() {
            return new LinkedHashSet<>(selections);
        }

        @Override
        public List<EarningsSyncTarget> targets(final Collection<UUID> securityIds) {
            return new ArrayList<>(securityIds.stream().map(securities::get).toList());
        }

        @Override
        public Instant lastSuccessAt() {
            return null;
        }

        @Override
        public Saved save(final UUID securityId, final List<EarningsEventDTO> read,
                final String provider, final Instant retrievedAt) {
            final Map<LocalDate, EarningsEventDTO> stored =
                    events.computeIfAbsent(securityId, id -> new TreeMap<>());
            int created = 0;
            for (final EarningsEventDTO event : read) {
                if (stored.put(event.getAnnouncementDate(), event) == null) {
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
