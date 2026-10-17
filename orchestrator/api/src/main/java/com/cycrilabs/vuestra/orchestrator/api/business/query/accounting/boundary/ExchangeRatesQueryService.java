package com.cycrilabs.vuestra.orchestrator.api.business.query.accounting.boundary;

import java.util.UUID;

import jakarta.validation.Valid;

import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.ExchangeRateDTO;
import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.ExchangeRateSyncDTO;
import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.ExchangeRatesFilterDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

public interface ExchangeRatesQueryService {
    ListDTO<ExchangeRateDTO> read(@Valid final ExchangeRatesFilterDTO filter);

    ExchangeRateDTO read(final UUID id) throws DataNotFoundException;

    ExchangeRateSyncDTO readSync() throws DataNotFoundException;
}
