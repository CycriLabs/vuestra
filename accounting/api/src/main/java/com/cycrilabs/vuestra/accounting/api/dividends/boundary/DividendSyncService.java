package com.cycrilabs.vuestra.accounting.api.dividends.boundary;

import com.cycrilabs.vuestra.accounting.api.dividends.entity.DividendDataUnavailableException;
import com.cycrilabs.vuestra.accounting.api.dividends.entity.DividendSyncDTO;
import com.cycrilabs.vuestra.accounting.api.dividends.entity.DividendSyncInProgressException;
import com.cycrilabs.vuestra.accounting.api.dividends.entity.SyncDividendsDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

/**
 * Synchronizes the dividends of the held securities with the configured dividend data provider;
 * see {@code vuestra.accounting.dividends} and {@code vuestra.accounting.dividends.sync}.
 */
public interface DividendSyncService {
    /**
     * Starts the synchronization in the background and returns the started run with the status
     * {@code RUNNING} at once; its progress and result are read with {@link #read()}. A failed run
     * gets the status {@code FAILED}, it is not thrown. In validate-only mode, only the request is
     * validated and {@code null} is returned.
     *
     * @throws DividendDataUnavailableException if dividend data is disabled or the provider is
     *         not configured, e.g. has no API key
     * @throws DividendSyncInProgressException if another run is in progress
     */
    DividendSyncDTO synchronize(SyncDividendsDTO payload);

    /**
     * Reads the running or else the last finished run, scheduled or manual, since the start of
     * the application.
     *
     * @throws DataNotFoundException if no run was started yet
     */
    DividendSyncDTO read() throws DataNotFoundException;
}
