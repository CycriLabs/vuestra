package com.cycrilabs.vuestra.accounting.core.marketdata.control;

import java.util.List;
import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.marketdata.boundary.MarketDataService;
import com.cycrilabs.vuestra.accounting.api.marketdata.entity.InstrumentDTO;
import com.cycrilabs.vuestra.accounting.api.marketdata.entity.SecurityFundamentalsDTO;
import com.cycrilabs.vuestra.accounting.core.investments.boundary.InvestmentsRepository;
import com.cycrilabs.vuestra.accounting.core.investments.entity.Security;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

/**
 * Not transactional on purpose: the provider is called over the network and must not hold a
 * database transaction open.
 */
@RequiredArgsConstructor
@RequestScoped
public class MarketDataServiceImpl implements MarketDataService {
    private final MarketDataProviders providers;
    private final MarketDataConfig config;
    private final InvestmentsRepository repository;

    @Override
    public ListDTO<InstrumentDTO> searchInstruments(final String search) {
        final String text = search == null ? "" : search.trim();
        final List<InstrumentDTO> data = text.isEmpty()
                ? List.of()
                : providers.active()
                        .map(provider -> provider.search(text, config.searchLimit()))
                        .orElse(List.of());
        return new ListDTO<>(data, Long.valueOf(data.size()));
    }

    @Override
    public InstrumentDTO readInstrument(final String symbol) throws DataNotFoundException {
        return providers.require()
                .instrument(symbol.trim())
                .orElseThrow(() -> new DataNotFoundException("No instrument " + symbol
                        + " found"));
    }

    @Override
    public SecurityFundamentalsDTO readFundamentals(final UUID securityId)
            throws DataNotFoundException {
        final Security security = repository.findSecurity(securityId);
        final InstrumentIdentity identity = new InstrumentIdentity(security.getTicker(),
                security.getExchangeOperatingMic(), security.getIsin());
        final SecurityFundamentalsDTO fundamentals = providers.require()
                .fundamentals(identity)
                .orElseThrow(() -> new DataNotFoundException("No market data for the security "
                        + security.getTicker() + " found"));
        fundamentals.setSecurityId(security.getId());
        return fundamentals;
    }
}
