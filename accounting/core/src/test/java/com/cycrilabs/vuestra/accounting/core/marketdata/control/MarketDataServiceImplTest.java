package com.cycrilabs.vuestra.accounting.core.marketdata.control;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.accounting.api.marketdata.entity.MarketDataUnavailableException;
import com.cycrilabs.vuestra.accounting.api.marketdata.entity.SecurityFundamentalsDTO;
import com.cycrilabs.vuestra.accounting.core.investments.boundary.InvestmentsRepository;
import com.cycrilabs.vuestra.accounting.core.investments.entity.Security;
import com.cycrilabs.vuestra.integrations.marketdata.api.boundary.MarketDataProvider;
import com.cycrilabs.vuestra.integrations.marketdata.api.entity.Instrument;
import com.cycrilabs.vuestra.integrations.marketdata.api.entity.Quote;
import com.cycrilabs.vuestra.integrations.marketdata.api.entity.SecurityFundamentals;
import com.cycrilabs.vuestra.integrations.shared.entity.InstrumentIdentity;
import com.cycrilabs.vuestra.integrations.shared.entity.ProviderUnavailableException;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

class MarketDataServiceImplTest {
    private static final Instant NOW = Instant.parse("2026-10-20T12:00:00Z");
    private static final Duration MAX_AGE = Duration.ofHours(12);

    private final Security security = security();
    private final FakeProvider provider = new FakeProvider();
    private final FakeProviders providers = new FakeProviders(provider);
    private final FakeStore store = new FakeStore();
    private final MarketDataServiceImpl service = new MarketDataServiceImpl(providers,
            new FakeConfig(), new FakeRepository(security), store, new MarketDataMapperImpl(),
            Clock.fixed(NOW, ZoneOffset.UTC));

    private static Security security() {
        final Security security = new Security();
        security.setId(UUID.randomUUID());
        security.setTicker("SAP");
        security.setExchangeOperatingMic("XETR");
        security.setCurrency("EUR");
        return security;
    }

    private SecurityFundamentalsDTO fundamentals(final String trailingPe,
            final Instant retrievedAt) {
        final SecurityFundamentalsDTO fundamentals = new SecurityFundamentalsDTO();
        fundamentals.setSecurityId(security.getId());
        fundamentals.setProvider(FakeProvider.ID);
        fundamentals.setTrailingPe(new BigDecimal(trailingPe));
        fundamentals.setRetrievedAt(retrievedAt);
        return fundamentals;
    }

    private static SecurityFundamentals read(final String trailingPe) {
        final SecurityFundamentals fundamentals = new SecurityFundamentals();
        fundamentals.setProvider(FakeProvider.ID);
        fundamentals.setTrailingPe(new BigDecimal(trailingPe));
        fundamentals.setRetrievedAt(NOW);
        return fundamentals;
    }

    @Test
    void servesStoredKeyFiguresYoungerThanTheMaximumAge() throws DataNotFoundException {
        store.stored.put(security.getId(), fundamentals("28.93", NOW.minus(Duration.ofHours(11))));
        provider.fundamentals = read("30.00");

        final SecurityFundamentalsDTO result = service.readFundamentals(security.getId());

        assertThat(result.getTrailingPe()).isEqualByComparingTo("28.93");
        assertThat(provider.requests).isZero();
        assertThat(store.saved).isEmpty();
    }

    @Test
    void readsAndStoresKeyFiguresOlderThanTheMaximumAge() throws DataNotFoundException {
        store.stored.put(security.getId(), fundamentals("28.93", NOW.minus(MAX_AGE)));
        provider.fundamentals = read("30.00");

        final SecurityFundamentalsDTO result = service.readFundamentals(security.getId());

        assertThat(result.getTrailingPe()).isEqualByComparingTo("30.00");
        assertThat(result.getSecurityId()).isEqualTo(security.getId());
        assertThat(store.saved).containsExactly(result);
    }

    @Test
    void readsAndStoresKeyFiguresIfNoneAreStored() throws DataNotFoundException {
        provider.fundamentals = read("30.00");

        final SecurityFundamentalsDTO result = service.readFundamentals(security.getId());

        assertThat(result.getTrailingPe()).isEqualByComparingTo("30.00");
        assertThat(provider.requests).isOne();
        assertThat(store.saved).containsExactly(result);
    }

    @Test
    void servesStoredKeyFiguresIfTheProviderIsUnavailable() throws DataNotFoundException {
        store.stored.put(security.getId(), fundamentals("28.93", NOW.minus(Duration.ofDays(3))));
        provider.failure = new ProviderUnavailableException("Yahoo Finance is not reachable");

        final SecurityFundamentalsDTO result = service.readFundamentals(security.getId());

        assertThat(result.getTrailingPe()).isEqualByComparingTo("28.93");
        assertThat(store.saved).isEmpty();
    }

    @Test
    void servesStoredKeyFiguresIfMarketDataIsDisabled() throws DataNotFoundException {
        store.stored.put(security.getId(), fundamentals("28.93", NOW.minus(Duration.ofDays(3))));
        providers.disabled = true;

        assertThat(service.readFundamentals(security.getId()).getTrailingPe())
                .isEqualByComparingTo("28.93");
    }

    @Test
    void failsIfTheProviderIsUnavailableAndNoKeyFiguresAreStored() {
        provider.failure = new ProviderUnavailableException("Yahoo Finance is not reachable");

        assertThatThrownBy(() -> service.readFundamentals(security.getId()))
                .isInstanceOf(MarketDataUnavailableException.class);
    }

    @Test
    void failsIfTheProviderDoesNotKnowTheSecurity() {
        assertThatThrownBy(() -> service.readFundamentals(security.getId()))
                .isInstanceOf(DataNotFoundException.class);
    }

    @Test
    void servesTheReadKeyFiguresIfTheyCannotBeStored() throws DataNotFoundException {
        provider.fundamentals = read("30.00");
        store.saveFailure = new IllegalStateException("database unavailable");

        assertThat(service.readFundamentals(security.getId()).getTrailingPe())
                .isEqualByComparingTo("30.00");
    }

    private static class FakeConfig implements MarketDataConfig {
        @Override
        public String provider() {
            return FakeProvider.ID;
        }

        @Override
        public int searchLimit() {
            return 10;
        }

        @Override
        public Duration fundamentalsMaxAge() {
            return MAX_AGE;
        }
    }

    private static class FakeProvider implements MarketDataProvider {
        static final String ID = "fake";

        private SecurityFundamentals fundamentals;
        private RuntimeException failure;
        private int requests;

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
            requests++;
            if (failure != null) {
                throw failure;
            }
            return Optional.ofNullable(fundamentals);
        }

        @Override
        public Optional<Quote> quote(final InstrumentIdentity identity) {
            return Optional.empty();
        }
    }

    private static class FakeProviders extends MarketDataProviders {
        private final MarketDataProvider provider;
        private boolean disabled;

        FakeProviders(final MarketDataProvider provider) {
            super(null, null);
            this.provider = provider;
        }

        @Override
        public Optional<MarketDataProvider> active() {
            return disabled ? Optional.empty() : Optional.of(provider);
        }
    }

    private static class FakeRepository extends InvestmentsRepository {
        private final Security security;

        FakeRepository(final Security security) {
            super(null);
            this.security = security;
        }

        @Override
        public Security findSecurity(final UUID id) throws DataNotFoundException {
            if (!security.getId().equals(id)) {
                throw new DataNotFoundException("No security with given ID found");
            }
            return security;
        }
    }

    private static class FakeStore extends SecurityFundamentalsStore {
        private final Map<UUID, SecurityFundamentalsDTO> stored = new HashMap<>();
        private final List<SecurityFundamentalsDTO> saved = new ArrayList<>();
        private RuntimeException saveFailure;

        FakeStore() {
            super(null, null);
        }

        @Override
        public Optional<SecurityFundamentalsDTO> find(final UUID securityId) {
            return Optional.ofNullable(stored.get(securityId));
        }

        @Override
        public void save(final SecurityFundamentalsDTO fundamentals) {
            if (saveFailure != null) {
                throw saveFailure;
            }
            saved.add(fundamentals);
        }
    }
}
