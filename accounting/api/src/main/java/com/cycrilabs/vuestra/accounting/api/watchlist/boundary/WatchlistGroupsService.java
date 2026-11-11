package com.cycrilabs.vuestra.accounting.api.watchlist.boundary;

import java.util.List;
import java.util.UUID;

import com.cycrilabs.vuestra.accounting.api.watchlist.entity.CreateWatchlistGroupDTO;
import com.cycrilabs.vuestra.accounting.api.watchlist.entity.DuplicateWatchlistGroupException;
import com.cycrilabs.vuestra.accounting.api.watchlist.entity.InvalidWatchlistGroupException;
import com.cycrilabs.vuestra.accounting.api.watchlist.entity.ReorderWatchlistGroupsDTO;
import com.cycrilabs.vuestra.accounting.api.watchlist.entity.UpdateWatchlistGroupDTO;
import com.cycrilabs.vuestra.accounting.api.watchlist.entity.WatchlistGroupDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

/**
 * Named groups that organize the watchlist.
 */
public interface WatchlistGroupsService {
    /**
     * Reads the group with the number of watched securities in it.
     */
    WatchlistGroupDTO read(UUID groupId) throws DataNotFoundException;

    /**
     * Creates the group after all existing groups.
     *
     * @throws DuplicateWatchlistGroupException
     *         if another group has the same name regardless of case
     */
    WatchlistGroupDTO create(CreateWatchlistGroupDTO payload);

    /**
     * Renames the group.
     *
     * @throws DuplicateWatchlistGroupException
     *         if another group has the same name regardless of case
     */
    WatchlistGroupDTO update(UUID groupId, UpdateWatchlistGroupDTO payload)
            throws DataNotFoundException;

    /**
     * Deletes the group; its securities stay on the watchlist and keep their other groups.
     */
    void delete(UUID groupId) throws DataNotFoundException;

    /**
     * Orders the groups as given and responds with all groups in their new order.
     *
     * @throws InvalidWatchlistGroupException
     *         if the ids are not exactly the ids of the existing groups
     */
    List<WatchlistGroupDTO> reorder(ReorderWatchlistGroupsDTO payload);
}
