package com.cycrilabs.vuestra.accounting.core.marketdata.control;

import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;

import com.cycrilabs.vuestra.accounting.api.marketdata.boundary.MarketDataService;
import com.cycrilabs.vuestra.accounting.api.marketdata.entity.InstrumentDTO;
import com.cycrilabs.vuestra.accounting.api.marketdata.entity.MarketDataUnavailableException;
import com.cycrilabs.vuestra.accounting.api.marketdata.entity.SecurityFundamentalsDTO;
import com.cycrilabs.vuestra.accounting.core.investments.boundary.InvestmentsRepository;
import com.cycrilabs.vuestra.accounting.core.investments.entity.Security;
import com.cycrilabs.vuestra.accounting.core.securityicons.control.SecurityIcons;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

import io.quarkus.logging.Log;

/**
 * Not transactional on purpose: the provider is called over the network and must not hold a
 * database transaction open.
 */
@RequestScoped
public class MarketDataServiceImpl implements MarketDataService {
    private final MarketDataProviders providers;
    private final MarketDataConfig config;
    private final InvestmentsRepository repository;
    private final SecurityFundamentalsStore fundamentalsStore;
    private final SecurityIcons icons;
    private final Clock clock;

    @Inject
    public MarketDataServiceImpl(final MarketDataProviders providers,
            final MarketDataConfig config, final InvestmentsRepository repository,
            final SecurityFundamentalsStore fundamentalsStore, final SecurityIcons icons) {
        this(providers, config, repository, fundamentalsStore, icons, Clock.systemUTC());
    }

    MarketDataServiceImpl(final MarketDataProviders providers, final MarketDataConfig config,
            final InvestmentsRepository repository,
            final SecurityFundamentalsStore fundamentalsStore, final SecurityIcons icons,
            final Clock clock) {
        this.providers = providers;
        this.config = config;
        this.repository = repository;
        this.fundamentalsStore = fundamentalsStore;
        this.icons = icons;
        this.clock = clock;
    }

    @Override
    public ListDTO<InstrumentDTO> searchInstruments(final String search) {
        final String text = search == null ? "" : search.trim();
        final List<InstrumentDTO> data = text.isEmpty()
                ? List.of()
                : providers.active()
                        .map(provider -> provider.search(text, config.searchLimit()))
                        .orElse(List.of());
        data.forEach(this::setIconUrl);
        return new ListDTO<>(data, Long.valueOf(data.size()));
    }

    @Override
    public InstrumentDTO readInstrument(final String symbol) throws DataNotFoundException {
        final InstrumentDTO instrument = providers.require()
                .instrument(symbol.trim())
                .orElseThrow(() -> new DataNotFoundException("No instrument " + symbol
                        + " found"));
        setIconUrl(instrument);
        return instrument;
    }

    /**
     * Serves the stored key figures while they are younger than
     * {@link MarketDataConfig#fundamentalsMaxAge()}; otherwise reads and stores them, or serves the
     * stored ones if the provider is unavailable.
     */
    @Override
    public SecurityFundamentalsDTO readFundamentals(final UUID securityId)
            throws DataNotFoundException {
        final Security security = repository.findSecurity(securityId);
        final Optional<SecurityFundamentalsDTO> stored = fundamentalsStore.find(securityId);
        final Instant now = Instant.now(clock);
        if (stored.filter(fundamentals -> isFresh(fundamentals, now)).isPresent()) {
            return stored.get();
        }
        final InstrumentIdentity identity = new InstrumentIdentity(security.getTicker(),
                security.getExchangeOperatingMic(), security.getIsin());
        final Optional<SecurityFundamentalsDTO> live;
        try {
            live = providers.require().fundamentals(identity);
        } catch (final MarketDataUnavailableException e) {
            if (stored.isPresent()) {
                Log.warnf("Serving the stored key figures of %s: %s", security.getTicker(),
                        e.getMessage());
                return stored.get();
            }
            throw e;
        }
        final SecurityFundamentalsDTO fundamentals = live
                .orElseThrow(() -> new DataNotFoundException("No market data for the security "
                        + security.getTicker() + " found"));
        fundamentals.setSecurityId(security.getId());
        try {
            fundamentalsStore.save(fundamentals);
        } catch (final RuntimeException e) {
            Log.errorf(e, "The key figures of %s could not be stored", security.getTicker());
        }
        return fundamentals;
    }

    private void setIconUrl(final InstrumentDTO instrument) {
        instrument.setIconUrl(icons.iconUrl(instrument));
    }

    private boolean isFresh(final SecurityFundamentalsDTO fundamentals, final Instant now) {
        return fundamentals.getRetrievedAt().plus(config.fundamentalsMaxAge()).isAfter(now);
    }
}
