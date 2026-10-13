package com.cycrilabs.vuestra.accounting.web.marketdata.boundary;

import jakarta.enterprise.context.RequestScoped;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.ServiceUnavailableException;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.marketdata.boundary.MarketDataService;
import com.cycrilabs.vuestra.accounting.api.marketdata.entity.InstrumentDTO;
import com.cycrilabs.vuestra.accounting.api.marketdata.entity.MarketDataUnavailableException;
import com.cycrilabs.vuestra.accounting.client.rest.marketdata.boundary.MarketDataResource;
import com.cycrilabs.vuestra.accounting.client.rest.marketdata.entity.InstrumentsFilterParamDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@RequestScoped
public class MarketDataResourceImpl implements MarketDataResource {
    private final MarketDataService controller;

    @Override
    public ListDTO<InstrumentDTO> searchInstruments(final InstrumentsFilterParamDTO filter) {
        try {
            return controller.searchInstruments(filter.getSearch());
        } catch (final MarketDataUnavailableException e) {
            throw new ServiceUnavailableException(e.getMessage());
        }
    }

    @Override
    public InstrumentDTO readInstrument(final String symbol) {
        try {
            return controller.readInstrument(symbol);
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e.getMessage());
        } catch (final MarketDataUnavailableException e) {
            throw new ServiceUnavailableException(e.getMessage());
        }
    }
}
