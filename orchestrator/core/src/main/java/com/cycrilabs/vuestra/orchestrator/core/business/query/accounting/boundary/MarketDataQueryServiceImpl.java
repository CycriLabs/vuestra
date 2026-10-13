package com.cycrilabs.vuestra.orchestrator.core.business.query.accounting.boundary;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.marketdata.boundary.MarketDataService;
import com.cycrilabs.vuestra.accounting.api.marketdata.entity.InstrumentDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.query.accounting.boundary.MarketDataQueryService;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@RequestScoped
public class MarketDataQueryServiceImpl implements MarketDataQueryService {
    private final MarketDataService service;

    @Override
    public ListDTO<InstrumentDTO> searchInstruments(final String search) {
        return service.searchInstruments(search);
    }

    @Override
    public InstrumentDTO readInstrument(final String symbol) throws DataNotFoundException {
        return service.readInstrument(symbol);
    }
}
