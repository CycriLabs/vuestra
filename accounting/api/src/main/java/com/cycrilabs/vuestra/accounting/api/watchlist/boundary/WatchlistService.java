package com.cycrilabs.vuestra.accounting.api.watchlist.boundary;

import java.util.UUID;

import com.cycrilabs.vuestra.accounting.api.watchlist.entity.AddWatchlistEntryDTO;
import com.cycrilabs.vuestra.accounting.api.watchlist.entity.WatchlistEntryDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

public interface WatchlistService {
    /**
     * Lists the watched securities ordered by ticker.
     */
    ListDTO<WatchlistEntryDTO> read();

    /**
     * Adds the security to the watchlist; a security that is already watched is not added again,
     * its existing entry is returned instead.
     */
    WatchlistEntryDTO add(AddWatchlistEntryDTO payload) throws DataNotFoundException;

    /**
     * Removes the security from the watchlist.
     */
    void remove(UUID securityId) throws DataNotFoundException;
}
