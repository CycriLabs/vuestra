package com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.tasks;

import java.util.Collection;
import java.util.UUID;

import com.cycrilabs.vuestra.accounting.api.watchlist.boundary.WatchlistGroupsService;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.entity.ProcessValidationError;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

/**
 * Checks of the validating tasks of watchlist processes.
 */
final class WatchlistTaskValidations {
    private WatchlistTaskValidations() {
    }

    /**
     * Fails with a {@link ProcessValidationError} if one of the groups does not exist.
     *
     * @param groupIds
     *         ids of the groups; {@code null} if none are given
     */
    static void requireGroups(final WatchlistGroupsService watchlistGroupsService,
            final Collection<UUID> groupIds) {
        if (groupIds == null) {
            return;
        }
        for (final UUID groupId : groupIds) {
            try {
                watchlistGroupsService.read(groupId);
            } catch (final DataNotFoundException e) {
                throw new ProcessValidationError(e.getMessage());
            }
        }
    }
}
