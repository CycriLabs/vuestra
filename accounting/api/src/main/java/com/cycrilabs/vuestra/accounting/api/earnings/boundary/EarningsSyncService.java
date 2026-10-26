package com.cycrilabs.vuestra.accounting.api.earnings.boundary;

import com.cycrilabs.vuestra.accounting.api.earnings.entity.EarningsDataUnavailableException;
import com.cycrilabs.vuestra.accounting.api.earnings.entity.EarningsSyncDTO;
import com.cycrilabs.vuestra.accounting.api.earnings.entity.EarningsSyncInProgressException;
import com.cycrilabs.vuestra.accounting.api.earnings.entity.SyncEarningsDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

/**
 * Synchronizes the earnings of the watched and held securities with the configured earnings data
 * provider; see {@code vuestra.accounting.earnings} and {@code vuestra.accounting.earnings.sync}.
 */
public interface EarningsSyncService {
    /**
     * Starts the synchronization in the background and returns the started run with the status
     * {@code RUNNING} at once; its progress and result are read with {@link #read()}. A failed run
     * gets the status {@code FAILED}, it is not thrown. In validate-only mode, only the request is
     * validated and {@code null} is returned.
     *
     * @throws EarningsDataUnavailableException if earnings data is disabled or the provider is
     *         not configured, e.g. has no API key
     * @throws EarningsSyncInProgressException if another run is in progress
     */
    EarningsSyncDTO synchronize(SyncEarningsDTO payload);

    /**
     * Reads the running or else the last finished run, scheduled or manual, since the start of
     * the application.
     *
     * @throws DataNotFoundException if no run was started yet
     */
    EarningsSyncDTO read() throws DataNotFoundException;
}
