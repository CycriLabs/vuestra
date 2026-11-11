package com.cycrilabs.vuestra.accounting.api.watchlist.boundary;

import java.util.UUID;

import com.cycrilabs.vuestra.accounting.api.watchlist.entity.AddWatchlistEntryDTO;
import com.cycrilabs.vuestra.accounting.api.watchlist.entity.UpdateWatchlistEntryGroupsDTO;
import com.cycrilabs.vuestra.accounting.api.watchlist.entity.UpdateWatchlistEntryNotesDTO;
import com.cycrilabs.vuestra.accounting.api.watchlist.entity.WatchlistDTO;
import com.cycrilabs.vuestra.accounting.api.watchlist.entity.WatchlistEntryDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

public interface WatchlistService {
    /**
     * Lists the watched securities ordered by ticker with their latest price, their latest key
     * figures and the outcome of their last price synchronization, together with all groups of
     * the watchlist in their order.
     */
    WatchlistDTO read();

    /**
     * Reads the entry of the watched security with its latest price and key figures; an
     * unwatched security raises a {@link DataNotFoundException}.
     */
    WatchlistEntryDTO readEntry(UUID securityId) throws DataNotFoundException;

    /**
     * Adds the security to the watchlist with the given groups and note; a security that is
     * already watched is not added again, its existing entry is returned unchanged instead.
     * Unknown groups raise a {@link DataNotFoundException}.
     */
    WatchlistEntryDTO add(AddWatchlistEntryDTO payload) throws DataNotFoundException;

    /**
     * Removes the security from the watchlist.
     */
    void remove(UUID securityId) throws DataNotFoundException;

    /**
     * Replaces the groups of the watched security; an unwatched security or unknown groups raise
     * a {@link DataNotFoundException}.
     */
    WatchlistEntryDTO updateGroups(UUID securityId, UpdateWatchlistEntryGroupsDTO payload)
            throws DataNotFoundException;

    /**
     * Replaces the note of the watched security; {@code null} or a blank note clears it. An
     * unwatched security raises a {@link DataNotFoundException}.
     */
    WatchlistEntryDTO updateNotes(UUID securityId, UpdateWatchlistEntryNotesDTO payload)
            throws DataNotFoundException;
}
