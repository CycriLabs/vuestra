package com.cycrilabs.vuestra.accounting.core.investments.control;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.tuple;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.accounting.api.investments.entity.SecurityPriceDTO;
import com.cycrilabs.vuestra.accounting.api.investments.entity.SecurityPriceSyncDTO;
import com.cycrilabs.vuestra.accounting.api.investments.entity.SecurityPriceSyncFailureDTO;
import com.cycrilabs.vuestra.accounting.api.investments.entity.SecurityPriceSyncInProgressException;
import com.cycrilabs.vuestra.accounting.api.investments.entity.SecurityPriceSyncStatus;
import com.cycrilabs.vuestra.accounting.api.investments.entity.SecurityPriceSyncTrigger;
import com.cycrilabs.vuestra.accounting.api.investments.entity.SetProviderSecurityPriceDTO;
import com.cycrilabs.vuestra.accounting.api.marketdata.entity.MarketDataUnavailableException;
import com.cycrilabs.vuestra.accounting.api.marketdata.entity.QuoteDTO;
import com.cycrilabs.vuestra.accounting.api.marketdata.entity.SecurityFundamentalsDTO;
import com.cycrilabs.vuestra.accounting.core.marketdata.control.MarketDataMapper;
import com.cycrilabs.vuestra.accounting.core.marketdata.control.MarketDataMapperImpl;
import com.cycrilabs.vuestra.accounting.core.marketdata.control.MarketDataProviders;
import com.cycrilabs.vuestra.integrations.marketdata.api.boundary.MarketDataProvider;
import com.cycrilabs.vuestra.integrations.marketdata.api.entity.Instrument;
import com.cycrilabs.vuestra.integrations.marketdata.api.entity.Quote;
import com.cycrilabs.vuestra.integrations.marketdata.api.entity.SecurityFundamentals;
import com.cycrilabs.vuestra.integrations.shared.entity.InstrumentIdentity;
import com.cycrilabs.vuestra.integrations.shared.entity.ProviderRateLimitException;
import com.cycrilabs.vuestra.integrations.shared.entity.ProviderUnavailableException;

class SecurityPriceSynchronizerTest {
    private static final LocalDate DAY = LocalDate.of(2026, 10, 16);
    private static final Instant CLOSE = Instant.parse("2026-10-16T15:30:00Z");
    private static final LocalDateTime STARTED = LocalDateTime.of(2026, 10, 16, 18, 0);
    private static final MarketDataMapper MAPPER = new MarketDataMapperImpl();

    private final FakeProvider provider = new FakeProvider();
    private final FakeStore store = new FakeStore();
    private final SecurityPriceSynchronizer synchronizer =
            new SecurityPriceSynchronizer(null, store, MAPPER);

    private static Quote quote(final String price, final String currency) {
        final Quote quote = new Quote();
        quote.setPrice(new BigDecimal(price));
        quote.setCurrency(currency);
        quote.setPriceDate(DAY);
        quote.setPriceTime(CLOSE);
        quote.setProvider(FakeProvider.ID);
        return quote;
    }

    private static SecurityFundamentals fundamentals(final String trailingPe) {
        final SecurityFundamentals fundamentals = new SecurityFundamentals();
        fundamentals.setProvider(FakeProvider.ID);
        fundamentals.setTrailingPe(new BigDecimal(trailingPe));
        fundamentals.setRetrievedAt(CLOSE);
        return fundamentals;
    }

    private static SecurityPriceSyncTarget target(final String ticker) {
        return new SecurityPriceSyncTarget(UUID.randomUUID(), ticker, "EUR",
                new InstrumentIdentity(ticker, "XETR", null));
    }

    private SecurityPriceSyncDTO synchronize(final Set<UUID> securityIds) {
        final SecurityPriceSyncRun run = new SecurityPriceSyncRun(
                SecurityPriceSyncTrigger.MANUAL, FakeProvider.ID, STARTED, null);
        synchronizer.synchronize(run, provider, securityIds);
        return run.finish(STARTED.plusSeconds(5));
    }

    @Test
    void storesTheQuotesOfTheSelectedSecuritiesAsPricesOfTheirDay() {
        final SecurityPriceSyncTarget sap = store.add(target("SAP"), true);
        final SecurityPriceSyncTarget bmw = store.add(target("BMW"), true);
        provider.quotes.put("SAP", quote("201.50", "EUR"));
        provider.quotes.put("BMW", quote("78.12", "EUR"));

        final SecurityPriceSyncDTO result = synchronize(null);

        assertThat(result.getStatus()).isEqualTo(SecurityPriceSyncStatus.SUCCEEDED);
        assertThat(result.getSecurities()).isEqualTo(2);
        assertThat(result.getSucceeded()).isEqualTo(2);
        assertThat(store.prices.get(sap.securityId()))
                .extracting(SetProviderSecurityPriceDTO::getDate,
                        SetProviderSecurityPriceDTO::getPrice,
                        SetProviderSecurityPriceDTO::getPriceTime,
                        SetProviderSecurityPriceDTO::getSource)
                .containsExactly(tuple(DAY, new BigDecimal("201.50"), CLOSE, FakeProvider.ID));
        assertThat(store.prices.get(bmw.securityId()))
                .extracting(SetProviderSecurityPriceDTO::getPrice)
                .containsExactly(new BigDecimal("78.12"));
        assertThat(store.attempts.keySet()).containsExactlyInAnyOrder(sap.securityId(),
                bmw.securityId());
        assertThat(store.attempts.values()).containsOnly(Optional.empty());
    }

    @Test
    void synchronizesOnlyTheGivenSecurities() {
        final SecurityPriceSyncTarget sap = store.add(target("SAP"), false);
        store.add(target("BMW"), true);
        provider.quotes.put("SAP", quote("201.50", "EUR"));
        provider.quotes.put("BMW", quote("78.12", "EUR"));
        final UUID unknown = UUID.randomUUID();

        final SecurityPriceSyncDTO result =
                synchronize(new LinkedHashSet<>(List.of(sap.securityId(), unknown)));

        assertThat(result.getStatus()).isEqualTo(SecurityPriceSyncStatus.PARTIALLY_FAILED);
        assertThat(result.getSecurities()).isEqualTo(2);
        assertThat(result.getSucceeded()).isEqualTo(1);
        assertThat(result.getFailures())
                .extracting(SecurityPriceSyncFailureDTO::getSecurityId,
                        SecurityPriceSyncFailureDTO::getTicker)
                .containsExactly(tuple(unknown, null));
        assertThat(provider.requested).containsExactly("SAP");
        assertThat(store.prices).containsOnlyKeys(sap.securityId());
    }

    @Test
    void continuesAfterAFailingSecurity() {
        final SecurityPriceSyncTarget sap = store.add(target("SAP"), true);
        final SecurityPriceSyncTarget bmw = store.add(target("BMW"), true);
        final SecurityPriceSyncTarget vow = store.add(target("VOW3"), true);
        provider.failures.put("SAP",
                new ProviderUnavailableException("Yahoo Finance is not reachable"));
        provider.quotes.put("VOW3", quote("95.00", "EUR"));

        final SecurityPriceSyncDTO result = synchronize(null);

        assertThat(result.getStatus()).isEqualTo(SecurityPriceSyncStatus.PARTIALLY_FAILED);
        assertThat(result.getSucceeded()).isEqualTo(1);
        assertThat(result.getFailed()).isEqualTo(2);
        assertThat(result.getError()).isNull();
        assertThat(result.getFailures())
                .extracting(SecurityPriceSyncFailureDTO::getTicker,
                        SecurityPriceSyncFailureDTO::getMessage)
                .containsExactlyInAnyOrder(tuple("SAP", "Yahoo Finance is not reachable"),
                        tuple("BMW", "fake returned no price"));
        assertThat(store.prices).containsOnlyKeys(vow.securityId());
        assertThat(store.attempts).containsEntry(sap.securityId(),
                        Optional.of("Yahoo Finance is not reachable"))
                .containsEntry(bmw.securityId(), Optional.of("fake returned no price"))
                .containsEntry(vow.securityId(), Optional.empty());
    }

    @Test
    void stopsAtARateLimit() {
        store.add(target("SAP"), true);
        store.add(target("BMW"), true);
        store.add(target("VOW3"), true);
        provider.quotes.put("SAP", quote("201.50", "EUR"));
        provider.failures.put("BMW", new ProviderRateLimitException(
                "Yahoo Finance rejected the lookup because of too many requests"));
        provider.quotes.put("VOW3", quote("95.00", "EUR"));

        final SecurityPriceSyncDTO result = synchronize(null);

        assertThat(provider.requested).containsExactly("SAP", "BMW");
        assertThat(result.getStatus()).isEqualTo(SecurityPriceSyncStatus.PARTIALLY_FAILED);
        assertThat(result.getSucceeded()).isEqualTo(1);
        assertThat(result.getFailed()).isEqualTo(1);
        assertThat(result.getError()).contains("too many requests")
                .contains("1 securities were not synchronized");
        assertThat(store.attempts).hasSize(2);
    }

    @Test
    void failsIfTheFirstSecurityIsRateLimited() {
        store.add(target("SAP"), true);
        provider.failures.put("SAP", new ProviderRateLimitException("too many requests"));

        assertThat(synchronize(null).getStatus()).isEqualTo(SecurityPriceSyncStatus.FAILED);
    }

    @Test
    void rejectsQuotesInAnotherCurrency() {
        final SecurityPriceSyncTarget sap = store.add(target("SAP"), true);
        provider.quotes.put("SAP", quote("230.00", "USD"));

        final SecurityPriceSyncDTO result = synchronize(null);

        assertThat(result.getStatus()).isEqualTo(SecurityPriceSyncStatus.FAILED);
        assertThat(store.prices).isEmpty();
        assertThat(store.attempts.get(sap.securityId())).hasValueSatisfying(
                error -> assertThat(error).contains("USD").contains("EUR"));
    }

    @Test
    void countsPricesThatCannotBeSavedAsFailed() {
        store.add(target("SAP"), true);
        provider.quotes.put("SAP", quote("201.50", "EUR"));
        store.saveFailure = new IllegalStateException("database unavailable");

        final SecurityPriceSyncDTO result = synchronize(null);

        assertThat(result.getStatus()).isEqualTo(SecurityPriceSyncStatus.FAILED);
        assertThat(result.getFailures()).extracting(SecurityPriceSyncFailureDTO::getMessage)
                .containsExactly("database unavailable");
    }

    @Test
    void storesTheKeyFiguresReadWithTheQuote() {
        final SecurityPriceSyncTarget sap = store.add(target("SAP"), true);
        provider.quotes.put("SAP", quote("201.50", "EUR"));
        provider.fundamentals.put("SAP", fundamentals("28.93"));

        final SecurityPriceSyncDTO result = synchronize(null);

        assertThat(result.getStatus()).isEqualTo(SecurityPriceSyncStatus.SUCCEEDED);
        assertThat(store.fundamentals).containsOnlyKeys(sap.securityId());
        assertThat(store.fundamentals.get(sap.securityId()))
                .extracting(SecurityFundamentalsDTO::getSecurityId,
                        SecurityFundamentalsDTO::getTrailingPe)
                .containsExactly(sap.securityId(), new BigDecimal("28.93"));
    }

    @Test
    void storesTheKeyFiguresOfASecurityWithoutPrice() {
        final SecurityPriceSyncTarget sap = store.add(target("SAP"), true);
        provider.fundamentals.put("SAP", fundamentals("28.93"));

        final SecurityPriceSyncDTO result = synchronize(null);

        assertThat(result.getStatus()).isEqualTo(SecurityPriceSyncStatus.FAILED);
        assertThat(store.prices).isEmpty();
        assertThat(store.fundamentals).containsOnlyKeys(sap.securityId());
    }

    @Test
    void synchronizesThePriceIfTheKeyFiguresCannotBeStored() {
        final SecurityPriceSyncTarget sap = store.add(target("SAP"), true);
        provider.quotes.put("SAP", quote("201.50", "EUR"));
        provider.fundamentals.put("SAP", fundamentals("28.93"));
        store.fundamentalsFailure = new IllegalStateException("database unavailable");

        final SecurityPriceSyncDTO result = synchronize(null);

        assertThat(result.getStatus()).isEqualTo(SecurityPriceSyncStatus.SUCCEEDED);
        assertThat(store.prices).containsOnlyKeys(sap.securityId());
        assertThat(store.attempts).containsEntry(sap.securityId(), Optional.empty());
    }

    @Test
    void succeedsWithoutSelectedSecurities() {
        final SecurityPriceSyncDTO result = synchronize(null);

        assertThat(result.getStatus()).isEqualTo(SecurityPriceSyncStatus.SUCCEEDED);
        assertThat(result.getSecurities()).isZero();
    }

    @Test
    void convertsQuotesToPrices() {
        final SecurityPriceSyncTarget sap = target("SAP");

        final SetProviderSecurityPriceDTO price =
                SecurityPriceSynchronizer.toPrice(MAPPER.toDTO(quote("201.50", "EUR")), sap,
                        "yfinance");

        assertThat(price.getDate()).isEqualTo(DAY);
        assertThat(price.getPrice()).isEqualByComparingTo("201.50");
        assertThat(price.getPriceTime()).isEqualTo(CLOSE);
        assertThat(price.getSource()).isEqualTo("yfinance");
    }

    @Test
    void rejectsQuotesWithoutPositivePriceOrTime() {
        final SecurityPriceSyncTarget sap = target("SAP");
        final QuoteDTO zero = MAPPER.toDTO(quote("0", "EUR"));
        final QuoteDTO withoutTime = MAPPER.toDTO(quote("201.50", "EUR"));
        withoutTime.setPriceTime(null);

        assertThatThrownBy(() -> SecurityPriceSynchronizer.toPrice(zero, sap, "yfinance"))
                .isInstanceOf(SecurityPriceSynchronizer.InvalidQuoteException.class);
        assertThatThrownBy(() -> SecurityPriceSynchronizer.toPrice(withoutTime, sap, "yfinance"))
                .isInstanceOf(SecurityPriceSynchronizer.InvalidQuoteException.class);
    }

    private static void awaitFinished(final SecurityPriceSynchronizer synchronizer)
            throws InterruptedException {
        final long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(10);
        while (synchronizer.isRunning()) {
            assertThat(System.nanoTime()).as("run finished in time").isLessThan(deadline);
            Thread.sleep(10);
        }
    }

    @Test
    void startsARunInTheBackgroundAndKeepsTheLastSuccess() throws InterruptedException {
        final SecurityPriceSynchronizer started =
                new SecurityPriceSynchronizer(new FakeProviders(provider), store, MAPPER);
        final SecurityPriceSyncTarget sap = store.add(target("SAP"), true);
        provider.quotes.put("SAP", quote("201.50", "EUR"));
        try {
            final SecurityPriceSyncDTO running =
                    started.start(SecurityPriceSyncTrigger.MANUAL, null);
            assertThat(running.getStatus()).isEqualTo(SecurityPriceSyncStatus.RUNNING);
            assertThat(running.getTrigger()).isEqualTo(SecurityPriceSyncTrigger.MANUAL);
            assertThat(running.getProvider()).isEqualTo(FakeProvider.ID);
            awaitFinished(started);
            final SecurityPriceSyncDTO succeeded = started.current().orElseThrow();
            assertThat(succeeded.getStatus()).isEqualTo(SecurityPriceSyncStatus.SUCCEEDED);
            assertThat(succeeded.getLastSuccessAt()).isEqualTo(succeeded.getFinishedAt());
            assertThat(store.prices).containsOnlyKeys(sap.securityId());

            provider.quotes.clear();
            final SecurityPriceSyncDTO next =
                    started.start(SecurityPriceSyncTrigger.SCHEDULED, null);
            assertThat(next.getLastSuccessAt()).isEqualTo(succeeded.getFinishedAt());
            awaitFinished(started);
            final SecurityPriceSyncDTO failed = started.current().orElseThrow();
            assertThat(failed.getStatus()).isEqualTo(SecurityPriceSyncStatus.FAILED);
            assertThat(failed.getLastSuccessAt()).isEqualTo(succeeded.getFinishedAt());
        } finally {
            started.shutdown();
        }
    }

    @Test
    void rejectsAStartWhileARunIsInProgress() throws InterruptedException {
        final SecurityPriceSynchronizer started =
                new SecurityPriceSynchronizer(new FakeProviders(provider), store, MAPPER);
        store.add(target("SAP"), true);
        provider.quotes.put("SAP", quote("201.50", "EUR"));
        provider.gate = new CountDownLatch(1);
        try {
            started.start(SecurityPriceSyncTrigger.SCHEDULED, null);

            assertThat(started.isRunning()).isTrue();
            assertThatThrownBy(() -> started.start(SecurityPriceSyncTrigger.MANUAL, null))
                    .isInstanceOf(SecurityPriceSyncInProgressException.class);
            provider.gate.countDown();
            awaitFinished(started);
            assertThat(started.current().orElseThrow().getTrigger())
                    .isEqualTo(SecurityPriceSyncTrigger.SCHEDULED);
        } finally {
            provider.gate.countDown();
            started.shutdown();
        }
    }

    @Test
    void startsNoRunIfMarketDataIsDisabled() {
        final SecurityPriceSynchronizer started =
                new SecurityPriceSynchronizer(new FakeProviders(null), store, MAPPER);
        try {
            assertThatThrownBy(() -> started.start(SecurityPriceSyncTrigger.MANUAL, null))
                    .isInstanceOf(MarketDataUnavailableException.class);
            assertThat(started.isRunning()).isFalse();
            assertThat(started.current()).isEmpty();
        } finally {
            started.shutdown();
        }
    }

    private static class FakeProviders extends MarketDataProviders {
        private final MarketDataProvider provider;

        /**
         * @param provider the active provider; {@code null} if market data is disabled
         */
        FakeProviders(final MarketDataProvider provider) {
            super(null, null);
            this.provider = provider;
        }

        @Override
        public Optional<MarketDataProvider> active() {
            return Optional.ofNullable(provider);
        }
    }

    private static class FakeProvider implements MarketDataProvider {
        static final String ID = "fake";

        private final Map<String, Quote> quotes = new HashMap<>();
        private final Map<String, SecurityFundamentals> fundamentals = new HashMap<>();
        private final Map<String, RuntimeException> failures = new HashMap<>();
        private final List<String> requested = new ArrayList<>();
        /**
         * Holds every quote request until it is released; {@code null} to answer at once.
         */
        private volatile CountDownLatch gate;

        @Override
        public String id() {
            return ID;
        }

        @Override
        public List<Instrument> search(final String query, final int limit) {
            return List.of();
        }

        @Override
        public Optional<Instrument> instrument(final String symbol) {
            return Optional.empty();
        }

        @Override
        public Optional<SecurityFundamentals> fundamentals(final InstrumentIdentity identity) {
            return Optional.ofNullable(fundamentals.get(identity.ticker()));
        }

        @Override
        public Optional<Quote> quote(final InstrumentIdentity identity) {
            requested.add(identity.ticker());
            final CountDownLatch latch = gate;
            if (latch != null) {
                try {
                    latch.await();
                } catch (final InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
            if (failures.containsKey(identity.ticker())) {
                throw failures.get(identity.ticker());
            }
            return Optional.ofNullable(quotes.get(identity.ticker()));
        }
    }

    private static class FakeStore extends SecurityPriceSyncStore {
        private final Map<UUID, SecurityPriceSyncTarget> securities = new LinkedHashMap<>();
        private final Set<UUID> selected = new LinkedHashSet<>();
        private final Map<UUID, List<SetProviderSecurityPriceDTO>> prices = new HashMap<>();
        /**
         * Recorded attempts by security; the error is empty if the attempt succeeded.
         */
        private final Map<UUID, Optional<String>> attempts = new HashMap<>();
        private final Map<UUID, SecurityFundamentalsDTO> fundamentals = new HashMap<>();
        private RuntimeException saveFailure;
        private RuntimeException fundamentalsFailure;

        FakeStore() {
            super(null, null, null, null);
        }

        SecurityPriceSyncTarget add(final SecurityPriceSyncTarget target,
                final boolean watched) {
            securities.put(target.securityId(), target);
            if (watched) {
                selected.add(target.securityId());
            }
            return target;
        }

        @Override
        public Set<UUID> selectedSecurityIds() {
            return new LinkedHashSet<>(selected);
        }

        @Override
        public List<SecurityPriceSyncTarget> targets(final Collection<UUID> securityIds) {
            return securityIds.stream()
                    .filter(securities::containsKey)
                    .map(securities::get)
                    .toList();
        }

        @Override
        public SecurityPriceDTO setPrice(final UUID securityId,
                final SetProviderSecurityPriceDTO price) {
            if (saveFailure != null) {
                throw saveFailure;
            }
            prices.computeIfAbsent(securityId, id -> new ArrayList<>()).add(price);
            return new SecurityPriceDTO();
        }

        @Override
        public void setFundamentals(final UUID securityId,
                final SecurityFundamentalsDTO snapshot) {
            if (fundamentalsFailure != null) {
                throw fundamentalsFailure;
            }
            snapshot.setSecurityId(securityId);
            fundamentals.put(securityId, snapshot);
        }

        @Override
        public void recordAttempt(final UUID securityId, final Instant attemptedAt,
                final String error) {
            attempts.put(securityId, Optional.ofNullable(error));
        }
    }
}
