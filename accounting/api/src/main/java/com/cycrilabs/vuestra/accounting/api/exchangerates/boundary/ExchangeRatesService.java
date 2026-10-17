package com.cycrilabs.vuestra.accounting.api.exchangerates.boundary;

import java.util.UUID;

import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.ExchangeRateDTO;
import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.ExchangeRateSource;
import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.ExchangeRatesFilterDTO;
import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.InvalidExchangeRateException;
import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.SetExchangeRateDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

public interface ExchangeRatesService {
    /**
     * Creates the exchange rate or replaces the rate of the same currency pair and date. The rate
     * becomes {@link ExchangeRateSource#MANUAL}, so the synchronization does not overwrite it. In
     * validate-only mode, the rate is only validated and the result is not saved.
     *
     * @throws InvalidExchangeRateException if both currencies are the same
     */
    ExchangeRateDTO set(SetExchangeRateDTO payload);

    /**
     * @throws InvalidExchangeRateException if the start date is after the end date or a sort
     *         field is unknown
     */
    ListDTO<ExchangeRateDTO> read(ExchangeRatesFilterDTO filter);

    ExchangeRateDTO read(UUID id) throws DataNotFoundException;

    void delete(UUID id) throws DataNotFoundException;
}
