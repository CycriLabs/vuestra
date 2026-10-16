package com.cycrilabs.vuestra.accounting.api.exchangerates.boundary;

import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.ExchangeRateSyncDTO;
import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.ExchangeRateSyncInProgressException;
import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.ExchangeRateSyncUnavailableException;
import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.InvalidExchangeRateException;
import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.SyncExchangeRatesDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

/**
 * Synchronizes the exchange rates with the configured provider; see
 * {@code vuestra.accounting.exchange-rates.sync}.
 */
public interface ExchangeRateSyncService {
    /**
     * Starts the synchronization of the exchange rates of the date range in the background and
     * returns the started run with the status {@code RUNNING} at once; its progress and result
     * are read with {@link #read()}. A failed run gets the status {@code FAILED}, it is not
     * thrown. In validate-only mode, only the request is validated and {@code null} is returned.
     *
     * @throws InvalidExchangeRateException if the date range is invalid
     * @throws ExchangeRateSyncUnavailableException if the synchronization is disabled
     * @throws ExchangeRateSyncInProgressException if another run is in progress
     */
    ExchangeRateSyncDTO synchronize(SyncExchangeRatesDTO payload);

    /**
     * Reads the running or else the last finished run, scheduled or manual, since the start of
     * the application.
     *
     * @throws DataNotFoundException if no run was started yet
     */
    ExchangeRateSyncDTO read() throws DataNotFoundException;
}
