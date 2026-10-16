package com.cycrilabs.vuestra.orchestrator.core.business.query.accounting.boundary;

import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.exchangerates.boundary.ExchangeRateSyncService;
import com.cycrilabs.vuestra.accounting.api.exchangerates.boundary.ExchangeRatesService;
import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.ExchangeRateDTO;
import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.ExchangeRateSyncDTO;
import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.ExchangeRatesFilterDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.query.accounting.boundary.ExchangeRatesQueryService;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@RequestScoped
public class ExchangeRatesQueryServiceImpl implements ExchangeRatesQueryService {
    private final ExchangeRatesService service;
    private final ExchangeRateSyncService syncService;

    @Override
    public ListDTO<ExchangeRateDTO> read(final ExchangeRatesFilterDTO filter) {
        return service.read(filter);
    }

    @Override
    public ExchangeRateDTO read(final UUID id) throws DataNotFoundException {
        return service.read(id);
    }

    @Override
    public ExchangeRateSyncDTO readSync() throws DataNotFoundException {
        return syncService.read();
    }
}
