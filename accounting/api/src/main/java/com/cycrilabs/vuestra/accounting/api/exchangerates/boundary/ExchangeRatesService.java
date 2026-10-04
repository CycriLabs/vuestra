package com.cycrilabs.vuestra.accounting.api.exchangerates.boundary;

import java.util.UUID;

import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.ExchangeRateDTO;
import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.ExchangeRatesFilterDTO;
import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.SetExchangeRateDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

public interface ExchangeRatesService {
    /**
     * Creates the exchange rate or replaces the rate of the same currency pair and date.
     */
    ExchangeRateDTO set(SetExchangeRateDTO payload);

    ListDTO<ExchangeRateDTO> read(ExchangeRatesFilterDTO filter);

    ExchangeRateDTO read(UUID id) throws DataNotFoundException;

    void delete(UUID id) throws DataNotFoundException;
}
