package com.cycrilabs.vuestra.accounting.api.investments.boundary;

import com.cycrilabs.vuestra.accounting.api.investments.entity.SecurityPriceSyncDTO;
import com.cycrilabs.vuestra.accounting.api.investments.entity.SecurityPriceSyncInProgressException;
import com.cycrilabs.vuestra.accounting.api.investments.entity.SyncSecurityPricesDTO;
import com.cycrilabs.vuestra.accounting.api.marketdata.entity.MarketDataUnavailableException;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

/**
 * Synchronizes the prices of securities with the configured market-data provider; see {@code
 * vuestra.accounting.market-data} and {@code vuestra.accounting.securities.prices.sync}.
 */
public interface SecurityPriceSyncService {
    /**
     * Synchronizes the prices of the given or else the watched securities and returns the
     * finished run; while it runs, its progress is read with {@link #read()}. It runs in the calling
     * thread, which must not be in a transaction, and may take minutes. A failed run
     * gets the status {@code FAILED}, it is not thrown. In validate-only mode, only the request is
     * validated and {@code null} is returned.
     *
     * @throws MarketDataUnavailableException if market data is disabled
     * @throws SecurityPriceSyncInProgressException if another run is in progress
     */
    SecurityPriceSyncDTO synchronize(SyncSecurityPricesDTO payload);

    /**
     * Reads the running or else the last finished run, scheduled or manual, since the start of
     * the application.
     *
     * @throws DataNotFoundException if no run was started yet
     */
    SecurityPriceSyncDTO read() throws DataNotFoundException;
}
