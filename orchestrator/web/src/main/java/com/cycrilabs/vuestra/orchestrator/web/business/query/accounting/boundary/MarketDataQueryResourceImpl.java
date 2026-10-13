package com.cycrilabs.vuestra.orchestrator.web.business.query.accounting.boundary;

import jakarta.enterprise.context.RequestScoped;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.ServiceUnavailableException;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.marketdata.entity.InstrumentDTO;
import com.cycrilabs.vuestra.accounting.api.marketdata.entity.MarketDataUnavailableException;
import com.cycrilabs.vuestra.accounting.client.rest.marketdata.entity.InstrumentsFilterParamDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.query.accounting.boundary.MarketDataQueryService;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.query.accounting.boundary.MarketDataQueryResource;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@RequestScoped
public class MarketDataQueryResourceImpl implements MarketDataQueryResource {
    private final MarketDataQueryService service;

    @Override
    public ListDTO<InstrumentDTO> searchInstruments(final InstrumentsFilterParamDTO filter) {
        try {
            return service.searchInstruments(filter.getSearch());
        } catch (final MarketDataUnavailableException e) {
            throw new ServiceUnavailableException(e.getMessage());
        }
    }

    @Override
    public InstrumentDTO readInstrument(final String symbol) {
        try {
            return service.readInstrument(symbol);
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e);
        } catch (final MarketDataUnavailableException e) {
            throw new ServiceUnavailableException(e.getMessage());
        }
    }
}
